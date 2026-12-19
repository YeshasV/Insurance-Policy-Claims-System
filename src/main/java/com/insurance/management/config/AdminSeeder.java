
package com.insurance.management.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.insurance.management.entity.User;
import com.insurance.management.entity.UserRole;
import com.insurance.management.repository.UserRepository;

@Configuration
public class AdminSeeder {

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Bean
    public CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (adminEmail.isBlank() || adminPassword.isBlank()) {
                System.out.println(
                    "Admin creation skipped: credentials not configured."
                );
                return;
            }

            if (!userRepository.existsByEmail(adminEmail)) {

                User admin = new User();

                admin.setName("System Administrator");
                admin.setEmail(adminEmail);
                admin.setPassword(
                    passwordEncoder.encode(adminPassword)
                );
                admin.setRole(UserRole.ADMIN);

                userRepository.save(admin);

                System.out.println("Admin account created successfully.");

            } else {
                System.out.println("Admin account already exists.");
            }
        };
    }
}

