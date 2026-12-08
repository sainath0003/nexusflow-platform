package com.nexusflow.order.strategy;

import java.math.BigDecimal;

public record PricingCalculation(
        BigDecimal baseAmount,
        BigDecimal taxAmount,
        BigDecimal finalAmount
) {}