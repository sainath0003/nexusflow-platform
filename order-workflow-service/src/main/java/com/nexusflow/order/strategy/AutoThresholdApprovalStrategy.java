package com.nexusflow.order.strategy;

import com.nexusflow.order.dto.CreateOrderRequest;
import com.nexusflow.order.dto.TenantPolicy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("AUTO_THRESHOLD")
public class AutoThresholdApprovalStrategy implements ApprovalStrategy {

    @Override
    public String evaluateStatus(CreateOrderRequest request, BigDecimal finalAmount, TenantPolicy policy) {
        if (finalAmount.compareTo(policy.autoApproveLimit()) <= 0) {
            return "AUTO_APPROVED";
        }
        return "PENDING_MANAGER_APPROVAL";
    }
}