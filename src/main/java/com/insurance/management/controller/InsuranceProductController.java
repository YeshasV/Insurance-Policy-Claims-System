
package com.insurance.management.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.insurance.management.entity.InsuranceProduct;
import com.insurance.management.service.InsuranceProductService;

@RestController
@RequestMapping("/api/products")
public class InsuranceProductController {

    private final InsuranceProductService productService;

    public InsuranceProductController(
            InsuranceProductService productService) {
        this.productService = productService;
    }

    // Add product
    @PostMapping
    public ResponseEntity<InsuranceProduct> addProduct(
            @RequestBody InsuranceProduct product) {

        return ResponseEntity.ok(
                productService.addProduct(product));
    }

    // Get all products
    @GetMapping
    public ResponseEntity<List<InsuranceProduct>> getAllProducts() {

        return ResponseEntity.ok(
                productService.getAllProducts());
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<InsuranceProduct> getProductById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                productService.getProductById(id));
    }

    // Update product
    @PutMapping("/{id}")
    public ResponseEntity<InsuranceProduct> updateProduct(
            @PathVariable Long id,
            @RequestBody InsuranceProduct product) {

        return ResponseEntity.ok(
                productService.updateProduct(id, product));
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return ResponseEntity.ok(
                "Insurance product deleted successfully");
    }
    @GetMapping("/search")
    public ResponseEntity<List<InsuranceProduct>> searchProducts(
            @RequestParam String name) {

        return ResponseEntity.ok(
                productService.searchProducts(name));
    }
}
