package com.nexusflow.order.strategy;

import com.nexusflow.order.dto.CreateOrderRequest;
import com.nexusflow.order.dto.TenantPolicy;

public interface PricingStrategy {
    PricingCalculation calculate(CreateOrderRequest request, TenantPolicy policy);
}