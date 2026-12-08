package com.nexusflow.tenant.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "tenant_configurations")
@Getter
@Setter
@NoArgsConstructor
public class TenantConfiguration {

    @Id
    @Column(name = "tenant_id", length = 50)
    private String tenantId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    @Column(name = "approval_strategy", nullable = false, length = 50)
    private String approvalStrategy;

    @Column(name = "pricing_strategy", nullable = false, length = 50)
    private String pricingStrategy;

    @Column(name = "auto_approve_limit", nullable = false, precision = 12, scale = 2)
    private BigDecimal autoApproveLimit;

    @Column(name = "rate_limit_per_min", nullable = false)
    private int rateLimitPerMin;

    @Column(name = "webhook_url")
    private String webhookUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "feature_flags", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> featureFlags = new HashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "ui_branding", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> uiBranding = new HashMap<>();

    @Version
    private Long version;

    @Column(name = "updated_at")
    private Instant updatedAt = Instant.now();
}