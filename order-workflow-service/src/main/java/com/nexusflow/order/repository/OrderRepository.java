package com.nexusflow.order.repository;

import com.nexusflow.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    List<Order> findByTenantIdOrderByCreatedAtDesc(String tenantId);
    Optional<Order> findByIdAndTenantId(UUID id, String tenantId);
}