package com.insurance.management.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.insurance.management.dto.PolicyRequest;
import com.insurance.management.entity.Policy;
import com.insurance.management.entity.PolicyStatus;
import com.insurance.management.service.PolicyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    // Create policy
    @PostMapping
    public ResponseEntity<Policy> createPolicy(
            @Valid @RequestBody PolicyRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                policyService.createPolicy(request, authentication));
    }

    // Get all policies
    @GetMapping
    public ResponseEntity<List<Policy>> getAllPolicies(
            Authentication authentication) {

        return ResponseEntity.ok(
                policyService.getAllPolicies(authentication));
    }

    // Get policy by ID
    @GetMapping("/{id}")
    public ResponseEntity<Policy> getPolicyById(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                policyService.getPolicyById(id, authentication));
    }

    // Update policy status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Policy> updatePolicyStatus(
            @PathVariable Long id,
            @RequestParam PolicyStatus status,
            Authentication authentication) {

        return ResponseEntity.ok(
                policyService.updatePolicyStatus(
                        id, status, authentication));
    }

    // Delete policy
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePolicy(
            @PathVariable Long id,
            Authentication authentication) {

        policyService.deletePolicy(id, authentication);

        return ResponseEntity.ok(
                "Policy deleted successfully");
    }

    // Get policies by status
    @GetMapping("/status")
    public ResponseEntity<List<Policy>> getPoliciesByStatus(
            @RequestParam PolicyStatus status,
            Authentication authentication) {

        return ResponseEntity.ok(
                policyService.getPoliciesByStatus(
                        status, authentication));
    }
}