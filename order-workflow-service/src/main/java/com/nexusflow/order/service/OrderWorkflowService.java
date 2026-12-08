package com.nexusflow.order.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexusflow.common.context.TenantContext;
import com.nexusflow.common.event.OrderEvent;
import com.nexusflow.order.dto.CreateOrderRequest;
import com.nexusflow.order.dto.OrderResponse;
import com.nexusflow.order.dto.TenantPolicy;
import com.nexusflow.order.entity.Order;
import com.nexusflow.order.entity.OutboxEvent;
import com.nexusflow.order.repository.OrderRepository;
import com.nexusflow.order.repository.OutboxEventRepository;
import com.nexusflow.order.strategy.ApprovalStrategy;
import com.nexusflow.order.strategy.PricingCalculation;
import com.nexusflow.order.strategy.PricingStrategy;
import com.nexusflow.order.strategy.TenantStrategyRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderWorkflowService {

    private final TenantPolicyClient tenantPolicyClient;
    private final TenantRateLimiterService rateLimiterService;
    private final TenantStrategyRegistry strategyRegistry;
    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        String tenantId = TenantContext.requireTenantId();

        TenantPolicy policy = tenantPolicyClient.fetchPolicy(tenantId);
        rateLimiterService.checkRateLimit(tenantId, policy.rateLimitPerMin());

        PricingStrategy pricingStrategy = strategyRegistry.resolvePricing(policy.pricingStrategy());
        ApprovalStrategy approvalStrategy = strategyRegistry.resolveApproval(policy.approvalStrategy());

        PricingCalculation pricing = pricingStrategy.calculate(request, policy);
        String resolvedStatus = approvalStrategy.evaluateStatus(request, pricing.finalAmount(), policy);

        UUID orderId = UUID.randomUUID();
        Instant now = Instant.now();
        Map<String, Object> safeMetadata = request.metadata() != null ? new HashMap<>(request.metadata()) : new HashMap<>();

        Order order = new Order();
        order.setId(orderId);
        order.setTenantId(tenantId);
        order.setCustomerName(request.customerName());
        order.setItemSku(request.itemSku());
        order.setQuantity(request.quantity());
        order.setBaseAmount(pricing.baseAmount());
        order.setTaxAmount(pricing.taxAmount());
        order.setFinalAmount(pricing.finalAmount());
        order.setStatus(resolvedStatus);
        order.setMetadata(safeMetadata);
        order.setCreatedAt(now);
        orderRepository.save(order);

        UUID eventId = UUID.randomUUID();
        OrderEvent domainEvent = new OrderEvent(
                eventId,
                tenantId,
                orderId,
                "ORDER_" + resolvedStatus,
                order.getCustomerName(),
                order.getItemSku(),
                order.getQuantity(),
                order.getFinalAmount(),
                resolvedStatus,
                safeMetadata,
                now
        );

        OutboxEvent outbox = new OutboxEvent();
        outbox.setId(eventId);
        outbox.setTenantId(tenantId);
        outbox.setAggregateType("ORDER");
        outbox.setAggregateId(orderId.toString());
        outbox.setEventType(domainEvent.eventType());
        outbox.setPayload(serializeEvent(domainEvent));
        outbox.setStatus("PENDING");
        outbox.setCreatedAt(now);
        outboxEventRepository.save(outbox);

        log.info("Order [{}] processed for tenant [{}] via pricing=[{}], approval=[{}] -> status=[{}]",
                orderId, tenantId, policy.pricingStrategy(), policy.approvalStrategy(), resolvedStatus);

        return toResponse(order, policy.pricingStrategy(), policy.approvalStrategy());
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrdersForCurrentTenant() {
        String tenantId = TenantContext.requireTenantId();
        TenantPolicy policy = tenantPolicyClient.fetchPolicy(tenantId);
        return orderRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(o -> toResponse(o, policy.pricingStrategy(), policy.approvalStrategy()))
                .toList();
    }

    @Transactional
    public OrderResponse approveOrder(UUID orderId) {
        String tenantId = TenantContext.requireTenantId();
        TenantPolicy policy = tenantPolicyClient.fetchPolicy(tenantId);

        Order order = orderRepository.findByIdAndTenantId(orderId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found for tenant: " + orderId));

        order.setStatus("MANUALLY_APPROVED");
        orderRepository.save(order);

        UUID eventId = UUID.randomUUID();
        Instant now = Instant.now();
        OrderEvent approvedEvent = new OrderEvent(
                eventId, tenantId, order.getId(), "ORDER_MANUALLY_APPROVED",
                order.getCustomerName(), order.getItemSku(), order.getQuantity(),
                order.getFinalAmount(), order.getStatus(), order.getMetadata(), now
        );

        OutboxEvent outbox = new OutboxEvent();
        outbox.setId(eventId);
        outbox.setTenantId(tenantId);
        outbox.setAggregateType("ORDER");
        outbox.setAggregateId(order.getId().toString());
        outbox.setEventType(approvedEvent.eventType());
        outbox.setPayload(serializeEvent(approvedEvent));
        outbox.setStatus("PENDING");
        outbox.setCreatedAt(now);
        outboxEventRepository.save(outbox);

        return toResponse(order, policy.pricingStrategy(), policy.approvalStrategy());
    }

    private String serializeEvent(OrderEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize OrderEvent", e);
        }
    }

    private OrderResponse toResponse(Order order, String pricingStrategy, String approvalStrategy) {
        return new OrderResponse(
                order.getId(),
                order.getTenantId(),
                order.getCustomerName(),
                order.getItemSku(),
                order.getQuantity(),
                order.getBaseAmount(),
                order.getTaxAmount(),
                order.getFinalAmount(),
                order.getStatus(),
                pricingStrategy,
                approvalStrategy,
                order.getMetadata(),
                order.getCreatedAt()
        );
    }
}