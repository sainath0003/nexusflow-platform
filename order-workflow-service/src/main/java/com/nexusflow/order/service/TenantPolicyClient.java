package com.nexusflow.order.service;

import com.nexusflow.order.config.OrderServiceConfig.TenantServiceUnavailableException;
import com.nexusflow.order.dto.TenantPolicy;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantPolicyClient {

    private final RestClient tenantRestClient;

    @CircuitBreaker(name = "tenantConfigService", fallbackMethod = "policyFallback")
    public TenantPolicy fetchPolicy(String tenantId) {
        return tenantRestClient.get()
                .uri("/api/v1/tenants/{tenantId}/policy", tenantId)
                .retrieve()
                .body(TenantPolicy.class);
    }

    @SuppressWarnings("unused")
    private TenantPolicy policyFallback(String tenantId, Throwable ex) {
        log.error("Circuit breaker fallback triggered for tenant [{}]: {}", tenantId, ex.getMessage());
        throw new TenantServiceUnavailableException(
                "Unable to verify tenant policy for '" + tenantId + "'. Please retry shortly.");
    }
}