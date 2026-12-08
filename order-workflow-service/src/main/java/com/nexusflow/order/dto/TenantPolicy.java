package com.nexusflow.order.dto;

import java.math.BigDecimal;
import java.util.Map;

public record TenantPolicy(
        String tenantId,
        String companyName,
        String tier,
        boolean active,
        String approvalStrategy,
        String pricingStrategy,
        BigDecimal autoApproveLimit,
        int rateLimitPerMin,
        String webhookUrl,
        Map<String, Object> featureFlags,
        Map<String, Object> uiBranding
) {
    public boolean isFeatureEnabled(String flagKey) {
        return featureFlags != null && Boolean.TRUE.equals(featureFlags.get(flagKey));
    }
}