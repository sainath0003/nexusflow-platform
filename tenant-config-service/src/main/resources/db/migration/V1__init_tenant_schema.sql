CREATE TABLE tenants (
    tenant_id VARCHAR(50) PRIMARY KEY,
    company_name VARCHAR(150) NOT NULL,
    tier VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE tenant_configurations (
    tenant_id VARCHAR(50) PRIMARY KEY REFERENCES tenants(tenant_id),
    approval_strategy VARCHAR(50) NOT NULL,
    pricing_strategy VARCHAR(50) NOT NULL,
    auto_approve_limit NUMERIC(12, 2) NOT NULL DEFAULT 1000.00,
    rate_limit_per_min INT NOT NULL DEFAULT 60,
    webhook_url VARCHAR(255),
    feature_flags JSONB NOT NULL DEFAULT '{}'::jsonb,
    ui_branding JSONB NOT NULL DEFAULT '{}'::jsonb,
    version BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO tenants (tenant_id, company_name, tier, active) VALUES
('swiftmart', 'SwiftMart Retail Pvt Ltd', 'ENTERPRISE', TRUE),
('medcore', 'MedCore Pharma Distributors', 'REGULATED', TRUE);

INSERT INTO tenant_configurations (
    tenant_id, approval_strategy, pricing_strategy, auto_approve_limit,
    rate_limit_per_min, webhook_url, feature_flags, ui_branding
) VALUES
(
    'swiftmart',
    'AUTO_THRESHOLD',
    'STANDARD_GST',
    50000.00,
    300,
    'http://localhost:8083/mock-webhooks/swiftmart',
    '{"bulkDiscount": true, "expressDelivery": true}'::jsonb,
    '{"primaryColor": "#0f766e", "badge": "Enterprise Retail"}'::jsonb
),
(
    'medcore',
    'STRICT_COMPLIANCE',
    'PHARMA_EXEMPT',
    10000.00,
    40,
    'http://localhost:8083/mock-webhooks/medcore',
    '{"requireLicenseId": true, "coldChainAudit": true}'::jsonb,
    '{"primaryColor": "#1d4ed8", "badge": "Regulated Healthcare"}'::jsonb
);