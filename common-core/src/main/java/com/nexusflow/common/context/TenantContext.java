package com.nexusflow.common.context;

import org.slf4j.MDC;
import java.util.Optional;

public final class TenantContext {

    public static final String TENANT_HEADER = "X-Tenant-ID";
    public static final String MDC_TENANT_KEY = "tenantId";

    private static final ThreadLocal<String> CURRENT_TENANT = new InheritableThreadLocal<>();

    private TenantContext() {}

    public static void setTenantId(String tenantId) {
        if (tenantId != null && !tenantId.isBlank()) {
            String normalized = tenantId.trim().toLowerCase();
            CURRENT_TENANT.set(normalized);
            MDC.put(MDC_TENANT_KEY, normalized);
        }
    }

    public static String getTenantId() {
        return CURRENT_TENANT.get();
    }

    public static String requireTenantId() {
        return Optional.ofNullable(CURRENT_TENANT.get())
                .filter(id -> !id.isBlank())
                .orElseThrow(() -> new MissingTenantException("Missing required X-Tenant-ID header"));
    }

    public static void clear() {
        CURRENT_TENANT.remove();
        MDC.remove(MDC_TENANT_KEY);
    }
}