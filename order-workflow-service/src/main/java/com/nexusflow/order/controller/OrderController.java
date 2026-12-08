package com.nexusflow.order.controller;

import com.nexusflow.order.dto.CreateOrderRequest;
import com.nexusflow.order.dto.OrderResponse;
import com.nexusflow.order.service.OrderWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderWorkflowService orderWorkflowService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderWorkflowService.createOrder(request));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> listOrders() {
        return ResponseEntity.ok(orderWorkflowService.listOrdersForCurrentTenant());
    }

    @PatchMapping("/{orderId}/approve")
    public ResponseEntity<OrderResponse> approveOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(orderWorkflowService.approveOrder(orderId));
    }
}