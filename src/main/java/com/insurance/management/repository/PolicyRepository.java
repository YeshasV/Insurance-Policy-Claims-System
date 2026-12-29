package com.insurance.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.insurance.management.entity.Policy;
import com.insurance.management.entity.PolicyStatus;

public interface PolicyRepository extends JpaRepository<Policy, Long> {

    List<Policy> findByStatus(PolicyStatus status);

    List<Policy> findByCustomer_Email(String email);

    List<Policy> findByCustomer_EmailAndStatus(
            String email, PolicyStatus status);
    boolean existsByCustomer_CustomerId(Long customerId);
}