package com.nexusflow.order.strategy;

import com.nexusflow.order.dto.CreateOrderRequest;
import com.nexusflow.order.dto.TenantPolicy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component("STRICT_COMPLIANCE")
public class StrictComplianceApprovalStrategy implements ApprovalStrategy {

    @Override
    public String evaluateStatus(CreateOrderRequest request, BigDecimal finalAmount, TenantPolicy policy) {
        if (policy.isFeatureEnabled("requireLicenseId")) {
            Object license = request.metadata() != null ? request.metadata().get("drugLicenseNo") : null;
            if (license == null || license.toString().isBlank()) {
                throw new IllegalArgumentException(
                        "Compliance violation for " + policy.companyName() + ": 'drugLicenseNo' metadata is mandatory");
            }
        }
        return "PENDING_COMPLIANCE_APPROVAL";
    }
}