package com.insurance.management.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.insurance.management.dto.ClaimRequest;
import com.insurance.management.entity.*;
import com.insurance.management.repository.*;
import com.insurance.management.exception.ClaimNotFoundException;
import com.insurance.management.exception.PolicyNotFoundException;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;

    public ClaimService(
            ClaimRepository claimRepository,
            PolicyRepository policyRepository) {

        this.claimRepository = claimRepository;
        this.policyRepository = policyRepository;
    }

    // Check whether the logged-in user is an admin
    private boolean isAdmin(Authentication authentication) {

        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // Check whether the customer owns the policy
    private void checkPolicyOwnership(
            Policy policy, Authentication authentication) {

        if (!isAdmin(authentication) &&
                !policy.getCustomer().getEmail()
                    .equalsIgnoreCase(authentication.getName())) {

            throw new AccessDeniedException(
                    "You cannot access another customer's policy");
        }
    }

    // Check whether the customer owns the claim
    private void checkClaimOwnership(
            Claim claim, Authentication authentication) {

        checkPolicyOwnership(claim.getPolicy(), authentication);
    }

    // Submit a claim
    public Claim submitClaim(
            ClaimRequest request,
            Authentication authentication) {

        Policy policy = policyRepository
                .findById(request.getPolicyId())
                .orElseThrow(() ->
                    new PolicyNotFoundException("Policy not found"));

        checkPolicyOwnership(policy, authentication);

        if (request.getClaimAmount() <= 0 ||
                !Double.isFinite(request.getClaimAmount())) {

            throw new IllegalArgumentException(
                    "Claim amount must be a positive number");
        }

        if (request.getDescription() == null ||
                request.getDescription().isBlank()) {

            throw new IllegalArgumentException(
                    "Claim description is required");
        }

        if (policy.getStatus() != PolicyStatus.ACTIVE) {

            throw new IllegalArgumentException(
                    "Claims can only be submitted for active policies");
        }

        if (policy.getStartDate() == null ||
                policy.getEndDate() == null ||
                LocalDate.now().isBefore(policy.getStartDate()) ||
                LocalDate.now().isAfter(policy.getEndDate())) {

            throw new IllegalArgumentException(
                    "Policy is not within its coverage period");
        }

        Claim claim = new Claim();

        claim.setPolicy(policy);
        claim.setClaimAmount(request.getClaimAmount());
        claim.setDescription(request.getDescription());
        claim.setClaimDate(LocalDate.now());
        claim.setStatus(ClaimStatus.PENDING);

        return claimRepository.save(claim);
    }

    // Get all claims
    public List<Claim> getAllClaims(Authentication authentication) {

        if (isAdmin(authentication)) {
            return claimRepository.findAll();
        }

        return claimRepository.findByPolicy_Customer_Email(
                authentication.getName());
    }

    // Get claim by ID
    public Claim getClaimById(
            Long id, Authentication authentication) {

        Claim claim = claimRepository.findById(id)
                .orElseThrow(() ->
                    new ClaimNotFoundException(
                        "Claim not found with ID: " + id));

        checkClaimOwnership(claim, authentication);

        return claim;
    }

    // Update claim status - ADMIN only
    public Claim updateClaimStatus(
            Long id,
            ClaimStatus status,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            throw new AccessDeniedException(
                    "Only admins can update claim status");
        }

        Claim claim = getClaimById(id, authentication);

        claim.setStatus(status);

        return claimRepository.save(claim);
    }

    // Delete claim - ADMIN only
    public void deleteClaim(
            Long id, Authentication authentication) {

        if (!isAdmin(authentication)) {
            throw new AccessDeniedException(
                    "Only admins can delete claims");
        }

        Claim claim = getClaimById(id, authentication);

        claimRepository.delete(claim);
    }

    // Get claims belonging to a particular policy
    public List<Claim> getClaimsByPolicy(
            Long policyId, Authentication authentication) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() ->
                    new PolicyNotFoundException("Policy not found"));

        checkPolicyOwnership(policy, authentication);

        return claimRepository.findByPolicy_PolicyId(policyId);
    }
}