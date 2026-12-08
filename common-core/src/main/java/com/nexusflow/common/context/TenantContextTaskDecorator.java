package com.nexusflow.common.context;

import org.springframework.core.task.TaskDecorator;
import org.springframework.lang.NonNull;

public class TenantContextTaskDecorator implements TaskDecorator {

    @Override
    @NonNull
    public Runnable decorate(@NonNull Runnable runnable) {
        String capturedTenantId = TenantContext.getTenantId();
        return () -> {
            try {
                if (capturedTenantId != null) {
                    TenantContext.setTenantId(capturedTenantId);
                }
                runnable.run();
            } finally {
                TenantContext.clear();
            }
        };
    }
}