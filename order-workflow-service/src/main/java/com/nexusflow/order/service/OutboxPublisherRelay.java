package com.nexusflow.order.service;

import com.nexusflow.order.entity.OutboxEvent;
import com.nexusflow.order.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisherRelay {

    public static final String ORDER_EVENTS_TOPIC = "nexusflow.order.events";

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> pending = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc("PENDING");
        for (OutboxEvent event : pending) {
            try {
                ProducerRecord<String, String> record = new ProducerRecord<>(
                        ORDER_EVENTS_TOPIC,
                        event.getTenantId(),
                        event.getPayload()
                );
                record.headers().add("X-Tenant-ID", event.getTenantId().getBytes(StandardCharsets.UTF_8));
                record.headers().add("eventId", event.getId().toString().getBytes(StandardCharsets.UTF_8));

                kafkaTemplate.send(record).get(5, TimeUnit.SECONDS);

                event.setStatus("PUBLISHED");
                event.setPublishedAt(Instant.now());
                outboxRepository.save(event);
                log.info("Outbox relayed event [{}] type=[{}] for tenant=[{}]",
                        event.getId(), event.getEventType(), event.getTenantId());
            } catch (Exception ex) {
                log.error("Failed to relay outbox event [{}], will retry on next poll: {}",
                        event.getId(), ex.getMessage());
            }
        }
    }
}