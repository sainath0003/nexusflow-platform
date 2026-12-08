package com.nexusflow.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String tenantId,
        String customerName,
        String itemSku,
        int quantity,
        BigDecimal baseAmount,
        BigDecimal taxAmount,
        BigDecimal finalAmount,
        String status,
        String appliedPricingStrategy,
        String appliedApprovalStrategy,
        Map<String, Object> metadata,
        Instant createdAt
) {}