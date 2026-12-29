package com.insurance.management.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.insurance.management.dto.PolicyRequest;
import com.insurance.management.entity.*;
import com.insurance.management.repository.*;
import com.insurance.management.exception.CustomerNotFoundException;
import com.insurance.management.exception.ProductNotFoundException;
import com.insurance.management.exception.PolicyNotFoundException;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final CustomerRepository customerRepository;
    private final InsuranceProductRepository productRepository;

    public PolicyService(
            PolicyRepository policyRepository,
            CustomerRepository customerRepository,
            InsuranceProductRepository productRepository) {

        this.policyRepository = policyRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    // Check whether logged-in user is ADMIN
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // Only ADMIN can perform management operations
    private void requireAdmin(Authentication authentication) {
        if (!isAdmin(authentication)) {
            throw new AccessDeniedException(
                    "Only administrators can perform this operation");
        }
    }

    // Create policy
    public Policy createPolicy(
            PolicyRequest request,
            Authentication authentication) {

        Customer customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() ->
                    new CustomerNotFoundException("Customer not found"));

        // Customers can create policies only for themselves
        if (!isAdmin(authentication) &&
                !customer.getEmail().equalsIgnoreCase(
                        authentication.getName())) {

            throw new AccessDeniedException(
                    "You can create policies only for yourself");
        }

        InsuranceProduct product = productRepository
                .findById(request.getProductId())
                .orElseThrow(() ->
                    new ProductNotFoundException(
                            "Insurance product not found"));

        if (request.getStartDate() == null ||
                request.getEndDate() == null ||
                !request.getEndDate().isAfter(
                        request.getStartDate())) {

            throw new IllegalArgumentException(
                    "End date must be after start date");
        }

        Policy policy = new Policy();

        policy.setCustomer(customer);
        policy.setInsuranceProduct(product);
        policy.setStartDate(request.getStartDate());
        policy.setEndDate(request.getEndDate());
        policy.setStatus(PolicyStatus.ACTIVE);

        return policyRepository.save(policy);
    }

    // Get all policies
    public List<Policy> getAllPolicies(
            Authentication authentication) {

        if (isAdmin(authentication)) {
            return policyRepository.findAll();
        }

        return policyRepository.findByCustomer_Email(
                authentication.getName());
    }

    // Get policy by ID
    public Policy getPolicyById(
            Long id,
            Authentication authentication) {

        Policy policy = policyRepository.findById(id)
                .orElseThrow(() ->
                    new PolicyNotFoundException(
                            "Policy not found with ID: " + id));

        // Verify ownership
        if (!isAdmin(authentication) &&
                !policy.getCustomer().getEmail().equalsIgnoreCase(
                        authentication.getName())) {

            throw new AccessDeniedException(
                    "You are not authorized to access this policy");
        }

        return policy;
    }

    // Update policy status - ADMIN only
    public Policy updatePolicyStatus(
            Long id,
            PolicyStatus status,
            Authentication authentication) {

        requireAdmin(authentication);

        Policy policy = getPolicyById(id, authentication);

        policy.setStatus(status);

        return policyRepository.save(policy);
    }

    // Delete policy - ADMIN only
    public void deletePolicy(
            Long id,
            Authentication authentication) {

        requireAdmin(authentication);

        Policy policy = getPolicyById(id, authentication);

        policyRepository.delete(policy);
    }

    // Get policies by status
    public List<Policy> getPoliciesByStatus(
            PolicyStatus status,
            Authentication authentication) {

        if (isAdmin(authentication)) {
            return policyRepository.findByStatus(status);
        }

        return policyRepository.findByCustomer_EmailAndStatus(
                authentication.getName(), status);
    }
}