package com.insurance.management.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.insurance.management.dto.ClaimRequest;
import com.insurance.management.entity.Claim;
import com.insurance.management.entity.ClaimStatus;
import com.insurance.management.service.ClaimService;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // Submit claim
    @PostMapping
    public ResponseEntity<Claim> submitClaim(
            @RequestBody ClaimRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                claimService.submitClaim(request, authentication));
    }

    // Get all claims
    @GetMapping
    public ResponseEntity<List<Claim>> getAllClaims(
            Authentication authentication) {

        return ResponseEntity.ok(
                claimService.getAllClaims(authentication));
    }

    // Get claim by ID
    @GetMapping("/{id}")
    public ResponseEntity<Claim> getClaimById(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                claimService.getClaimById(id, authentication));
    }

    // Update claim status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Claim> updateClaimStatus(
            @PathVariable Long id,
            @RequestParam ClaimStatus status,
            Authentication authentication) {

        return ResponseEntity.ok(
                claimService.updateClaimStatus(
                        id, status, authentication));
    }

    // Delete claim
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteClaim(
            @PathVariable Long id,
            Authentication authentication) {

        claimService.deleteClaim(id, authentication);

        return ResponseEntity.ok(
                "Claim deleted successfully");
    }

    // Get claims by policy
    @GetMapping("/policy/{policyId}")
    public ResponseEntity<List<Claim>> getClaimsByPolicy(
            @PathVariable Long policyId,
            Authentication authentication) {

        return ResponseEntity.ok(
                claimService.getClaimsByPolicy(
                        policyId, authentication));
    }
}