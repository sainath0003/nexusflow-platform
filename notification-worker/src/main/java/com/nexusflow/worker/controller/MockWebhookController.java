package com.nexusflow.worker.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@RestController
@RequestMapping("/mock-webhooks")
@Slf4j
public class MockWebhookController {

    private final List<Map<String, Object>> receivedDeliveries = new CopyOnWriteArrayList<>();

    @PostMapping("/{tenantId}")
    public ResponseEntity<Void> receiveWebhook(
            @PathVariable String tenantId,
            @RequestBody Map<String, Object> payload) {
        log.info("WEBHOOK DELIVERED to company [{}]: {}", tenantId, payload);
        receivedDeliveries.add(Map.of(
                "tenantId", tenantId,
                "receivedAt", Instant.now().toString(),
                "payload", payload
        ));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/logs")
    public ResponseEntity<List<Map<String, Object>>> getDeliveryLogs() {
        return ResponseEntity.ok(receivedDeliveries);
    }
}
