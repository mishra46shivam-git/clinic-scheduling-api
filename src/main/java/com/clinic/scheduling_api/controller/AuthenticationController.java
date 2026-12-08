package com.clinic.scheduling_api.controller;

import com.clinic.scheduling_api.dto.AuthenticationRequest;
import com.clinic.scheduling_api.dto.AuthenticationResponse;
import com.clinic.scheduling_api.dto.RegisterRequest;
import com.clinic.scheduling_api.repository.UserRepository;
import com.clinic.scheduling_api.service.AuthenticationService;
import com.clinic.scheduling_api.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user registration, JWT login, and password recovery")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public record MessageResponse(String message) {}

    public record ForgotPasswordRequest(
            @Email(message = "Please provide a valid email address")
            @NotBlank(message = "Email is required")
            String email
    ) {}

    public record ResetPasswordRequest(
            @Email(message = "Please provide a valid email address")
            @NotBlank(message = "Email is required")
            String email,

            @NotBlank(message = "6-digit OTP is required")
            String otp,

            @Size(min = 6, message = "New password must be at least 6 characters")
            @NotBlank(message = "New password is required")
            String newPassword
    ) {}

    @PostMapping("/register")
    @Operation(summary = "Register a new user account")
    public ResponseEntity<AuthenticationResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authenticationService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and obtain a JWT bearer token")
    public ResponseEntity<AuthenticationResponse> login(
            @Valid @RequestBody AuthenticationRequest request
    ) {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Send a 6-digit password reset OTP to the registered email")
    public ResponseEntity<MessageResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request
    ) {
        userRepository.findByEmail(request.email().trim()).ifPresent(user -> {
            String otp = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
            user.setResetToken(otp);
            user.setResetTokenExpiry(Instant.now().plus(15, ChronoUnit.MINUTES));
            userRepository.save(user);

            emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstName(), otp);
        });

        return ResponseEntity.ok(new MessageResponse(
                "If an account exists for this email, a 6-digit reset code has been sent."
        ));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Verify 6-digit OTP and set a new password")
    public ResponseEntity<MessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request
    ) {
        var user = userRepository.findByEmail(request.email().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or reset code."));

        if (user.getResetToken() == null
                || !user.getResetToken().equals(request.otp().trim())
                || user.getResetTokenExpiry() == null
                || user.getResetTokenExpiry().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Invalid or expired password reset code.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse(
                "Password updated successfully. You can now log in."
        ));
    }
}