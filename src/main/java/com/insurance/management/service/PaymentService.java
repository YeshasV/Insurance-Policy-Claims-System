
package com.insurance.management.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.insurance.management.dto.PaymentRequest;
import com.insurance.management.entity.*;
import com.insurance.management.repository.PaymentRepository;
import com.insurance.management.repository.PolicyRepository;
import com.insurance.management.exception.PaymentNotFoundException;
import com.insurance.management.exception.PolicyNotFoundException;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PolicyRepository policyRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            PolicyRepository policyRepository) {

        this.paymentRepository = paymentRepository;
        this.policyRepository = policyRepository;
    }

    // Check whether the logged-in user is ADMIN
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

    // Check whether the customer owns the payment
    private void checkPaymentOwnership(
            Payment payment, Authentication authentication) {

        checkPolicyOwnership(payment.getPolicy(), authentication);
    }

    // Create payment
    public Payment makePayment(
            PaymentRequest request,
            Authentication authentication) {

        if (request.getPaymentMethod() == null) {
            throw new IllegalArgumentException(
                    "Payment method is required");
        }

        Policy policy = policyRepository
                .findById(request.getPolicyId())
                .orElseThrow(() ->
                    new PolicyNotFoundException("Policy not found"));

        checkPolicyOwnership(policy, authentication);

        if (policy.getStatus() != PolicyStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "Payment is allowed only for active policies");
        }

        double amount = policy.getInsuranceProduct()
                              .getPremiumAmount();

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Invalid insurance premium amount");
        }

        Payment payment = new Payment();

        payment.setPolicy(policy);
        payment.setAmount(amount);
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PENDING);

        return paymentRepository.save(payment);
    }

    // Get all payments
    public List<Payment> getAllPayments(
            Authentication authentication) {

        if (isAdmin(authentication)) {
            return paymentRepository.findAll();
        }

        return paymentRepository.findByPolicy_Customer_Email(
                authentication.getName());
    }

    // Get payment by ID
    public Payment getPaymentById(
            Long id, Authentication authentication) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() ->
                    new PaymentNotFoundException(
                        "Payment not found with ID: " + id));

        checkPaymentOwnership(payment, authentication);

        return payment;
    }

    // Update payment status - ADMIN only
    public Payment updatePaymentStatus(
            Long id,
            PaymentStatus status,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            throw new AccessDeniedException(
                    "Only ADMIN can update payment status");
        }

        if (status == null) {
            throw new IllegalArgumentException(
                    "Payment status is required");
        }

        Payment payment = getPaymentById(id, authentication);

        payment.setStatus(status);

        return paymentRepository.save(payment);
    }

    // Delete payment - ADMIN only
    public void deletePayment(
            Long id, Authentication authentication) {

        if (!isAdmin(authentication)) {
            throw new AccessDeniedException(
                    "Only ADMIN can delete payments");
        }

        Payment payment = getPaymentById(id, authentication);

        paymentRepository.delete(payment);
    }

    // Get payments by policy
    public List<Payment> getPaymentsByPolicy(
            Long policyId, Authentication authentication) {

        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() ->
                    new PolicyNotFoundException("Policy not found"));

        checkPolicyOwnership(policy, authentication);

        return paymentRepository.findByPolicy_PolicyId(policyId);
    }
}
