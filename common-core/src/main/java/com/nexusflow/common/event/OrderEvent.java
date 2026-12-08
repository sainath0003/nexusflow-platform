package com.nexusflow.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record OrderEvent(
        UUID eventId,
        String tenantId,
        UUID orderId,
        String eventType,
        String customerName,
        String itemSku,
        int quantity,
        BigDecimal finalAmount,
        String status,
        Map<String, Object> metadata,
        Instant occurredAt
) {}