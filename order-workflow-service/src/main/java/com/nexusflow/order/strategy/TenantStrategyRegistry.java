package com.nexusflow.order.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class TenantStrategyRegistry {

    private final Map<String, PricingStrategy> pricingStrategies;
    private final Map<String, ApprovalStrategy> approvalStrategies;

    public PricingStrategy resolvePricing(String key) {
        PricingStrategy strategy = pricingStrategies.get(key);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported pricing strategy configured: " + key);
        }
        return strategy;
    }

    public ApprovalStrategy resolveApproval(String key) {
        ApprovalStrategy strategy = approvalStrategies.get(key);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported approval strategy configured: " + key);
        }
        return strategy;
    }
}