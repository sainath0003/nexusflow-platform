package com.nexusflow.tenant.repository;

import com.nexusflow.tenant.entity.TenantConfiguration;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TenantConfigurationRepository extends JpaRepository<TenantConfiguration, String> {

    @EntityGraph(attributePaths = {"tenant"})
    Optional<TenantConfiguration> findWithTenantByTenantId(String tenantId);
}