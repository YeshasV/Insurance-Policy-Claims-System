package com.insurance.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.insurance.management.entity.Claim;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByPolicy_PolicyId(Long policyId);

    List<Claim> findByPolicy_Customer_Email(String email);
}