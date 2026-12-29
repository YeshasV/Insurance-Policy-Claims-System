
package com.insurance.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.insurance.management.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByPolicy_PolicyId(Long policyId);

    List<Payment> findByPolicy_Customer_Email(String email);

}
