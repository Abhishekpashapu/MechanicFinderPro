package com.mechanicfinder.controller;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication and user management endpoints")
public class AuthController {

    private final UserService userService;

    // ============================
    // EMAIL/PASSWORD REGISTRATION
    // ============================

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user account and returns JWT token")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        log.debug("Register request received for email: {}", request.getEmail());
        Map<String, Object> response = userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ============================
    // EMAIL/PASSWORD LOGIN
    // ============================

    @PostMapping("/login")
    @Operation(summary = "Login with email & password", description = "Authenticates user with email and password, returns JWT token")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        log.debug("Login request received for email: {}", request.getEmail());
        Map<String, Object> response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    // ============================
    // PHONE LOGIN - SEND OTP
    // ============================

    @PostMapping("/send-otp")
    @Operation(summary = "Send OTP to phone", description = "Generates and sends OTP to the given phone number for login")
    public ResponseEntity<Map<String, Object>> sendOtp(
            @Valid @RequestBody PhoneLoginRequest request,
            HttpServletRequest httpRequest) {
        log.debug("OTP request received for phone ending with: ****{}",
                request.getPhone().substring(Math.max(0, request.getPhone().length() - 4)));
        Map<String, Object> response = userService.sendOtp(request, httpRequest);
        return ResponseEntity.ok(response);
    }

    // ============================
    // VERIFY OTP & LOGIN
    // ============================

    @PostMapping("/verify-otp")
    @Operation(summary = "Verify OTP and login", description = "Verifies the OTP for phone login and returns JWT token with remember-me support")
    public ResponseEntity<AuthResponse> verifyOtp(
            @Valid @RequestBody OtpVerificationRequest request,
            HttpServletRequest httpRequest) {
        log.debug("OTP verification request for phone ending with: ****{}",
                request.getPhone().substring(Math.max(0, request.getPhone().length() - 4)));
        AuthResponse response = userService.verifyOtpAndLogin(request, httpRequest);
        return ResponseEntity.ok(response);
    }

    // ============================
    // TOKEN REFRESH
    // ============================

    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT token", description = "Exchange a valid refresh token for a new JWT token")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        log.debug("Token refresh request received");
        AuthResponse response = userService.refreshToken(refreshToken);
        return ResponseEntity.ok(response);
    }

    // ============================
    // LOGOUT
    // ============================

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Invalidates the refresh token and logs out the user")
    public ResponseEntity<Map<String, String>> logout(Principal principal) {
        if (principal != null) {
            userService.logout(principal.getName());
        }
        log.debug("Logout successful for user");
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @PostMapping("/logout/phone")
    @Operation(summary = "Logout by phone", description = "Logs out using phone number")
    public ResponseEntity<Map<String, String>> logoutByPhone(@RequestBody Map<String, String> request) {
        String phone = request.get("phone");
        if (phone != null) {
            userService.logoutByPhone(phone);
        }
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    // ============================
    // CURRENT USER
    // ============================

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Returns the currently authenticated user's profile")
    public ResponseEntity<UserDto> getCurrentUser(Principal principal) {
        UserDto user = userService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(user);
    }
}
