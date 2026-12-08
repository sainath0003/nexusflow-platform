package com.nexusflow.order.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;

public record CreateOrderRequest(
        @NotBlank String customerName,
        @NotBlank String itemSku,
        @Min(1) int quantity,
        @NotNull @DecimalMin("1.00") BigDecimal unitPrice,
        Map<String, Object> metadata
) {}