
package com.insurance.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.insurance.management.entity.InsuranceProduct;

public interface InsuranceProductRepository
        extends JpaRepository<InsuranceProduct, Long> {

    List<InsuranceProduct> findByProductNameContainingIgnoreCase(
            String productName);

}
