package com.nexusflow.tenant.controller;

import com.nexusflow.common.context.TenantContext;
import com.nexusflow.tenant.dto.TenantPolicyResponse;
import com.nexusflow.tenant.dto.UpdateTenantPolicyRequest;
import com.nexusflow.tenant.service.TenantPolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantPolicyController {

    private final TenantPolicyService policyService;

    @GetMapping("/current/policy")
    public ResponseEntity<TenantPolicyResponse> getCurrentTenantPolicy() {
        String tenantId = TenantContext.requireTenantId();
        return ResponseEntity.ok(policyService.getPolicyByTenantId(tenantId));
    }

    @GetMapping("/{tenantId}/policy")
    public ResponseEntity<TenantPolicyResponse> getTenantPolicy(@PathVariable String tenantId) {
        return ResponseEntity.ok(policyService.getPolicyByTenantId(tenantId));
    }

    @GetMapping
    public ResponseEntity<List<TenantPolicyResponse>> getAllTenants() {
        return ResponseEntity.ok(policyService.listAllTenants());
    }

    @PutMapping("/{tenantId}/policy")
    public ResponseEntity<TenantPolicyResponse> updateTenantPolicy(
            @PathVariable String tenantId,
            @Valid @RequestBody UpdateTenantPolicyRequest request) {
        return ResponseEntity.ok(policyService.updatePolicy(tenantId, request));
    }
}