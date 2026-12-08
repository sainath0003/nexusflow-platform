package com.nexusflow.order.strategy;

import com.nexusflow.order.dto.CreateOrderRequest;
import com.nexusflow.order.dto.TenantPolicy;

import java.math.BigDecimal;

public interface ApprovalStrategy {
    String evaluateStatus(CreateOrderRequest request, BigDecimal finalAmount, TenantPolicy policy);
}