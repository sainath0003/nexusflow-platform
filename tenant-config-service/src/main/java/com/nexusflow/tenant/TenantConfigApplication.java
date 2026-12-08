package com.nexusflow.tenant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication(scanBasePackages = {"com.nexusflow.tenant", "com.nexusflow.common"})
@EnableCaching
public class TenantConfigApplication {
    public static void main(String[] args) {
        SpringApplication.run(TenantConfigApplication.class, args);
    }
}