package com.nexusflow.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.nexusflow.order", "com.nexusflow.common"})
@EnableScheduling
public class OrderWorkflowApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderWorkflowApplication.class, args);
    }
}