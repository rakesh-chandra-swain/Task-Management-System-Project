package com.taskmanager.config;

import com.taskmanager.entity.User;
import com.taskmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a default ADMIN account on first startup if none exists.
 * Credentials: admin@taskmanager.com / admin123
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        try {
            if (!userRepository.existsByEmail("admin@taskmanager.com")) {
                User admin = User.builder()
                        .name("Admin")
                        .email("admin@taskmanager.com")
                        .password(passwordEncoder.encode("admin123"))
                        .role(User.Role.ADMIN)
                        .build();
                userRepository.save(admin);
                System.out.println(">>> Default admin created: admin@taskmanager.com / admin123");
            }
        } catch (Exception e) {
            System.err.println(">>> DataSeeder skipped: " + e.getMessage());
        }
    }
}
