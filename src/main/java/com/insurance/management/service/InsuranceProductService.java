
package com.insurance.management.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.insurance.management.entity.InsuranceProduct;
import com.insurance.management.repository.InsuranceProductRepository;
import com.insurance.management.exception.ProductNotFoundException;

@Service
public class InsuranceProductService {

    private final InsuranceProductRepository productRepository;

    public InsuranceProductService(
            InsuranceProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Add product
    public InsuranceProduct addProduct(InsuranceProduct product) {
        return productRepository.save(product);
    }

    // Get all products
    public List<InsuranceProduct> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public InsuranceProduct getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                    new ProductNotFoundException(
                        "Product not found with ID: " + id));
    }

    // Update product
    public InsuranceProduct updateProduct(
            Long id, InsuranceProduct updatedProduct) {

        InsuranceProduct product = getProductById(id);

        product.setProductName(updatedProduct.getProductName());
        product.setDescription(updatedProduct.getDescription());
        product.setPremiumAmount(updatedProduct.getPremiumAmount());
        product.setCoverageAmount(updatedProduct.getCoverageAmount());

        return productRepository.save(product);
    }

    // Delete product
    public void deleteProduct(Long id) {
        InsuranceProduct product = getProductById(id);
        productRepository.delete(product);
    }
    public List<InsuranceProduct> searchProducts(String name) {

        return productRepository
                .findByProductNameContainingIgnoreCase(name);
    }
}
