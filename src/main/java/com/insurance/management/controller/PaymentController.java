
package com.insurance.management.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.insurance.management.dto.PaymentRequest;
import com.insurance.management.entity.Payment;
import com.insurance.management.entity.PaymentStatus;
import com.insurance.management.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Make payment
    @PostMapping
    public ResponseEntity<Payment> makePayment(
            @RequestBody PaymentRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.makePayment(request, authentication));
    }

    // Get all payments
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments(
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.getAllPayments(authentication));
    }

    // Get payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(id, authentication));
    }

    // Update payment status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Payment> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam PaymentStatus status,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.updatePaymentStatus(
                        id, status, authentication));
    }

    // Delete payment
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePayment(
            @PathVariable Long id,
            Authentication authentication) {

        paymentService.deletePayment(id, authentication);

        return ResponseEntity.ok(
                "Payment deleted successfully");
    }

    // Get payments by policy
    @GetMapping("/policy/{policyId}")
    public ResponseEntity<List<Payment>> getPaymentsByPolicy(
            @PathVariable Long policyId,
            Authentication authentication) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByPolicy(
                        policyId, authentication));
    }
}
