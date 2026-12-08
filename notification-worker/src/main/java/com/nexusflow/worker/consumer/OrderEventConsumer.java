package com.nexusflow.worker.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexusflow.common.context.TenantContext;
import com.nexusflow.common.event.OrderEvent;
import com.nexusflow.worker.entity.ProcessedEvent;
import com.nexusflow.worker.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;
    private final RestClient webhookRestClient;

    @KafkaListener(topics = "nexusflow.order.events", groupId = "nexusflow-notification-group")
    @Transactional
    public void handleOrderEvent(ConsumerRecord<String, String> record, Acknowledgment ack) throws Exception {
        OrderEvent event = objectMapper.readValue(record.value(), OrderEvent.class);

        try {
            TenantContext.setTenantId(event.tenantId());

            if (processedEventRepository.existsById(event.eventId())) {
                log.warn("Duplicate event [{}] detected for tenant [{}]. Skipping safely.",
                        event.eventId(), event.tenantId());
                ack.acknowledge();
                return;
            }

            String webhookEndpoint = "http://localhost:8083/mock-webhooks/" + event.tenantId();
            webhookRestClient.post()
                    .uri(webhookEndpoint)
                    .body(Map.of(
                            "eventId", event.eventId(),
                            "eventType", event.eventType(),
                            "orderId", event.orderId(),
                            "customerName", event.customerName(),
                            "finalAmount", event.finalAmount(),
                            "status", event.status()
                    ))
                    .retrieve()
                    .toBodilessEntity();

            processedEventRepository.save(new ProcessedEvent(
                    event.eventId(),
                    event.tenantId(),
                    event.eventType(),
                    Instant.now()
            ));

            ack.acknowledge();
            log.info("Successfully processed & acknowledged event [{}] for tenant [{}]",
                    event.eventId(), event.tenantId());
        } finally {
            TenantContext.clear();
        }
    }
}