package com.society.maintenance.controller;

import com.society.maintenance.dto.AuthResponse;
import com.society.maintenance.dto.LoginRequest;
import com.society.maintenance.dto.RegisterRequest;
import com.society.maintenance.model.Role;
import com.society.maintenance.model.User;
import com.society.maintenance.repository.UserRepository;
import com.society.maintenance.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        if (userRepository.existsByFlatNumber(request.getFlatNumber())) {
            throw new RuntimeException("Flat number already registered");
        }

        User user = userRepository.save(User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .flatNumber(request.getFlatNumber())
                .role(Role.RESIDENT)
                .build());

        String token = jwtService.generateToken(
                new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), java.util.List.of()),
                user.getRole().name(),
                user.getId(),
                user.getName(),
                user.getFlatNumber()
        );

        return ResponseEntity.ok(AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .userId(user.getId())
                .name(user.getName())
                .flatNumber(user.getFlatNumber())
                .email(user.getEmail())
                .build());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(
                new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), java.util.List.of()),
                user.getRole().name(),
                user.getId(),
                user.getName(),
                user.getFlatNumber()
        );

        return ResponseEntity.ok(AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .userId(user.getId())
                .name(user.getName())
                .flatNumber(user.getFlatNumber())
                .email(user.getEmail())
                .build());
    }
}
