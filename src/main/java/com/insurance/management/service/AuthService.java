package com.insurance.management.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.insurance.management.dto.AuthResponse;
import com.insurance.management.dto.LoginRequest;
import com.insurance.management.dto.RegisterRequest;

import com.insurance.management.entity.User;
import com.insurance.management.entity.UserRole;
import com.insurance.management.entity.Customer;

import com.insurance.management.repository.UserRepository;
import com.insurance.management.repository.CustomerRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Registration
    @Transactional
    public String register(RegisterRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        // Check whether email already exists
        if (userRepository.existsByEmail(email)
                || customerRepository.existsByEmail(email)) {

            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        // Create User account
        User user = new User();

        user.setName(request.getName());
        user.setEmail(email);

        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setRole(UserRole.CUSTOMER);

        userRepository.save(user);

        // Create Customer profile
        Customer customer = new Customer();

        customer.setName(request.getName());
        customer.setEmail(email);
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setDateOfBirth(request.getDateOfBirth());

        customerRepository.save(customer);

        return "User and customer registered successfully";
    }

    // Login
    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password");
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(
                token,
                user.getEmail(),
                user.getRole().name()
        );
    }
}