package com.nexusflow.tenant.service;

import com.nexusflow.tenant.dto.TenantPolicyResponse;
import com.nexusflow.tenant.dto.UpdateTenantPolicyRequest;
import com.nexusflow.tenant.entity.TenantConfiguration;
import com.nexusflow.tenant.repository.TenantConfigurationRepository;
import com.nexusflow.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantPolicyService {

    private final TenantConfigurationRepository configRepository;
    private final TenantRepository tenantRepository;

    @Cacheable(value = "tenant-policies", key = "#tenantId.toLowerCase()")
    @Transactional(readOnly = true)
    public TenantPolicyResponse getPolicyByTenantId(String tenantId) {
        log.info("Cache MISS for tenant policy [{}]. Loading from PostgreSQL...", tenantId);
        TenantConfiguration cfg = configRepository.findWithTenantByTenantId(tenantId.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Unknown tenant: " + tenantId));

        if (!cfg.getTenant().isActive()) {
            throw new IllegalArgumentException("Tenant account is suspended: " + tenantId);
        }

        return mapToResponse(cfg);
    }

    @Transactional(readOnly = true)
    public List<TenantPolicyResponse> listAllTenants() {
        return tenantRepository.findAll().stream()
                .map(t -> getPolicyByTenantId(t.getTenantId()))
                .toList();
    }

    @CacheEvict(value = "tenant-policies", key = "#tenantId.toLowerCase()")
    @Transactional
    public TenantPolicyResponse updatePolicy(String tenantId, UpdateTenantPolicyRequest request) {
        log.info("Updating policy for tenant [{}] and evicting Redis cache", tenantId);
        TenantConfiguration cfg = configRepository.findWithTenantByTenantId(tenantId.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Unknown tenant: " + tenantId));

        cfg.setApprovalStrategy(request.approvalStrategy());
        cfg.setPricingStrategy(request.pricingStrategy());
        cfg.setAutoApproveLimit(request.autoApproveLimit());
        cfg.setRateLimitPerMin(request.rateLimitPerMin());
        cfg.setWebhookUrl(request.webhookUrl());
        cfg.setFeatureFlags(request.featureFlags());
        cfg.setUiBranding(request.uiBranding());
        cfg.setUpdatedAt(Instant.now());

        TenantConfiguration saved = configRepository.save(cfg);
        return mapToResponse(saved);
    }

    private TenantPolicyResponse mapToResponse(TenantConfiguration cfg) {
        return new TenantPolicyResponse(
                cfg.getTenantId(),
                cfg.getTenant().getCompanyName(),
                cfg.getTenant().getTier(),
                cfg.getTenant().isActive(),
                cfg.getApprovalStrategy(),
                cfg.getPricingStrategy(),
                cfg.getAutoApproveLimit(),
                cfg.getRateLimitPerMin(),
                cfg.getWebhookUrl(),
                cfg.getFeatureFlags(),
                cfg.getUiBranding()
        );
    }
}