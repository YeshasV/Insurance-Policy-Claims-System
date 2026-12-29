package com.insurance.management.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.insurance.management.entity.Customer;
import com.insurance.management.repository.CustomerRepository;
import com.insurance.management.exception.CustomerNotFoundException;
import com.insurance.management.exception.EmailAlreadyExistsException;
import com.insurance.management.repository.PolicyRepository;

@Service
public class CustomerService {
	private final PolicyRepository policyRepository;

    private final CustomerRepository customerRepository;

    public CustomerService(
            CustomerRepository customerRepository,
            PolicyRepository policyRepository) {

        this.customerRepository = customerRepository;
        this.policyRepository = policyRepository;
    }

    // Check whether the logged-in user is ADMIN
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // Check whether customer belongs to logged-in user
    private void checkOwnership(Customer customer,
                                Authentication authentication) {

        if (!isAdmin(authentication)
                && !customer.getEmail().equalsIgnoreCase(
                    authentication.getName())) {

            throw new AccessDeniedException(
                    "You are not allowed to access this customer");
        }
    }

    // Add customer
    public Customer addCustomer(Customer customer,
                                Authentication authentication) {

        if (!isAdmin(authentication)
                && !customer.getEmail().equalsIgnoreCase(
                    authentication.getName())) {

            throw new AccessDeniedException(
                    "You can only create your own customer profile");
        }

        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        return customerRepository.save(customer);
    }

    // Get all customers - ADMIN only
    public List<Customer> getAllCustomers(
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            throw new AccessDeniedException(
                    "Only ADMIN can view all customers");
        }

        return customerRepository.findAll();
    }

    // Get customer by ID
    public Customer getCustomerById(Long id,
                                    Authentication authentication) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() ->
                    new CustomerNotFoundException(
                        "Customer not found with ID: " + id));

        checkOwnership(customer, authentication);

        return customer;
    }

    // Update customer
    public Customer updateCustomer(Long id,
                                   Customer updatedCustomer,
                                   Authentication authentication) {

        Customer customer = getCustomerById(id, authentication);

        // Customers cannot change their account email
        if (!isAdmin(authentication)
                && !customer.getEmail().equalsIgnoreCase(
                    updatedCustomer.getEmail())) {

            throw new AccessDeniedException(
                    "You cannot change your registered email");
        }

        if (!customer.getEmail().equalsIgnoreCase(
                updatedCustomer.getEmail())
                && customerRepository.existsByEmail(
                    updatedCustomer.getEmail())) {

            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        customer.setName(updatedCustomer.getName());
        customer.setEmail(updatedCustomer.getEmail());
        customer.setPhone(updatedCustomer.getPhone());
        customer.setAddress(updatedCustomer.getAddress());
        customer.setDateOfBirth(updatedCustomer.getDateOfBirth());

        return customerRepository.save(customer);
    }

 // Delete customer - ADMIN only
    public void deleteCustomer(Long id,
                               Authentication authentication) {

        if (!isAdmin(authentication)) {
            throw new AccessDeniedException(
                    "Only ADMIN can delete customers");
        }

        Customer customer = getCustomerById(id, authentication);

        if (policyRepository.existsByCustomer_CustomerId(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete customer because existing policies are linked to this customer");
        }

        customerRepository.delete(customer);
    }

    // Get customer by email
    public Customer getCustomerByEmail(String email,
                                       Authentication authentication) {

        if (!isAdmin(authentication)
                && !email.equalsIgnoreCase(authentication.getName())) {

            throw new AccessDeniedException(
                    "You can only view your own customer profile");
        }

        return customerRepository.findByEmail(email)
                .orElseThrow(() ->
                    new CustomerNotFoundException(
                        "Customer not found with email: " + email));
    }

    // Search customers by name - ADMIN only
    public List<Customer> searchCustomersByName(
            String name, Authentication authentication) {

        if (!isAdmin(authentication)) {
            throw new AccessDeniedException(
                    "Only ADMIN can search customers");
        }

        return customerRepository
                .findByNameContainingIgnoreCase(name);
    }
    
}