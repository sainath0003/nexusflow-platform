package com.nexusflow.tenant.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;

public record UpdateTenantPolicyRequest(
        @NotBlank String approvalStrategy,
        @NotBlank String pricingStrategy,
        @NotNull @Min(0) BigDecimal autoApproveLimit,
        @Min(1) int rateLimitPerMin,
        String webhookUrl,
        @NotNull Map<String, Object> featureFlags,
        @NotNull Map<String, Object> uiBranding
) {}