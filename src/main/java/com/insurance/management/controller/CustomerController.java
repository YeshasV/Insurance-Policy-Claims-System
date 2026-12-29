package com.insurance.management.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.insurance.management.entity.Customer;
import com.insurance.management.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Add customer
    @PostMapping
    public ResponseEntity<Customer> addCustomer(
            @Valid @RequestBody Customer customer,
            Authentication authentication) {

        return ResponseEntity.ok(
                customerService.addCustomer(customer, authentication));
    }

    // Get all customers
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers(
            Authentication authentication) {

        return ResponseEntity.ok(
                customerService.getAllCustomers(authentication));
    }

    // Get customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                customerService.getCustomerById(id, authentication));
    }

    // Update customer
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody Customer customer,
            Authentication authentication) {

        return ResponseEntity.ok(
                customerService.updateCustomer(
                    id, customer, authentication));
    }

    // Delete customer
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(
            @PathVariable Long id,
            Authentication authentication) {

        customerService.deleteCustomer(id, authentication);

        return ResponseEntity.ok(
                "Customer deleted successfully");
    }

    // Search customers by name
    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchCustomers(
            @RequestParam String name,
            Authentication authentication) {

        return ResponseEntity.ok(
                customerService.searchCustomersByName(
                    name, authentication));
    }

    // Get customer by email
    @GetMapping("/email")
    public ResponseEntity<Customer> getCustomerByEmail(
            @RequestParam String email,
            Authentication authentication) {

        return ResponseEntity.ok(
                customerService.getCustomerByEmail(
                    email, authentication));
    }
}