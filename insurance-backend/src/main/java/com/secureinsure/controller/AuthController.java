package com.secureinsure.controller;

import com.secureinsure.dto.request.LoginRequest;
import com.secureinsure.dto.request.PasswordChangeRequest;
import com.secureinsure.dto.request.ProfileUpdateRequest;
import com.secureinsure.dto.request.RegisterRequest;
import com.secureinsure.dto.response.ApiResponse;
import com.secureinsure.dto.response.AuthResponse;
import com.secureinsure.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Authentication and authorization endpoints")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Login", description = "Authenticate user and return JWT token")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse authResponse = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", authResponse));
    }

    @PostMapping("/register")
    @Operation(summary = "Register", description = "Register a new user (default role: CUSTOMER)")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse authResponse = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("Registration successful", authResponse));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Logout current user (stateless - client discards token)")
    public ResponseEntity<ApiResponse<Void>> logout() {
        return ResponseEntity.ok(ApiResponse.success("Logout successful"));
    }

    @GetMapping("/me")
    @Operation(summary = "Current User", description = "Get current authenticated user details")
    public ResponseEntity<ApiResponse<AuthResponse>> getCurrentUser() {
        AuthResponse authResponse = authService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success("User details retrieved", authResponse));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update Profile", description = "Update current user's profile details")
    public ResponseEntity<ApiResponse<AuthResponse>> updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request) {
        AuthResponse authResponse = authService.updateProfile(request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", authResponse));
    }

    @PutMapping("/password")
    @Operation(summary = "Change Password", description = "Change current user's password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody PasswordChangeRequest request) {
        authService.changePassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password changed successfully"));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Forgot Password", description = "Request a password reset token")
    public ResponseEntity<ApiResponse<Map<String, String>>> forgotPassword(
            @RequestBody Map<String, String> request) {
        String email = request.get("email");
        String resetToken = authService.forgotPassword(email);
        return ResponseEntity.ok(ApiResponse.success(
                "Reset token generated. In production, this would be sent via email.",
                Map.of("resetToken", resetToken)));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset Password", description = "Reset password using reset token")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @RequestBody Map<String, String> request) {
        authService.resetPassword(
                request.get("email"),
                request.get("resetToken"),
                request.get("newPassword"));
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully. You can now sign in."));
    }
}
