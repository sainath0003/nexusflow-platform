package com.nexusflow.tenant.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

public record TenantPolicyResponse(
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
) implements Serializable {}