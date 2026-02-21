package com.society.maintenance.config;

import com.society.maintenance.model.Role;
import com.society.maintenance.model.User;
import com.society.maintenance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@society.com").isEmpty()) {
            userRepository.save(User.builder()
                    .name("Admin")
                    .email("admin@society.com")
                    .password(passwordEncoder.encode("admin123"))
                    .flatNumber("ADMIN-1")
                    .role(Role.ADMIN)
                    .build());
        }
    }
}
