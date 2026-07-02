package com.mechanicfinder.service;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.entity.Role;
import com.mechanicfinder.entity.User;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.exception.UnauthorizedException;
import com.mechanicfinder.repository.UserRepository;
import com.mechanicfinder.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final OtpService otpService;

    // ============================
    // EMAIL/PASSWORD REGISTRATION
    // ============================

    @Transactional
    public Map<String, Object> register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail().toLowerCase().trim())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .address(request.getAddress())
                .roles(Set.of(Role.ROLE_USER))
                .build();

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with id: {}", savedUser.getId());

        String token = jwtTokenProvider.generateToken(savedUser.getEmail(), savedUser.getRoles());
        String refreshToken = jwtTokenProvider.generateRefreshToken();
        savedUser.setRefreshToken(refreshToken);
        savedUser.setRefreshTokenExpiry(LocalDateTime.now().plusSeconds(
                jwtTokenProvider.getRefreshTokenExpirationMs() / 1000));
        userRepository.save(savedUser);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("refreshToken", refreshToken);
        response.put("tokenType", "Bearer");
        response.put("expiresIn", 86400000L);
        response.put("user", toDto(savedUser));
        return response;
    }

    // ============================
    // EMAIL/PASSWORD LOGIN
    // ============================

    public Map<String, Object> login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase().trim(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRoles());
        String refreshToken = jwtTokenProvider.generateRefreshToken();
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(LocalDateTime.now().plusSeconds(
                jwtTokenProvider.getRefreshTokenExpirationMs() / 1000));
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("refreshToken", refreshToken);
        response.put("tokenType", "Bearer");
        response.put("expiresIn", 86400000L);
        response.put("user", toDto(user));
        return response;
    }

    // ============================
    // PHONE LOGIN - SEND OTP
    // ============================

    @Transactional
    public Map<String, Object> sendOtp(PhoneLoginRequest request, HttpServletRequest httpRequest) {
        String phone = normalizePhone(request.getPhone());
        log.info("OTP request for phone: {}", maskPhone(phone));

        // Generate OTP
        boolean otpSent = otpService.generateOtp(phone);
        if (!otpSent) {
            throw new BadRequestException("Too many OTP requests. Please try again later.");
        }

        // Find or create user by phone
        Optional<User> existingUser = userRepository.findByPhone(phone);
        User user;
        boolean isNewUser = false;

        if (existingUser.isPresent()) {
            user = existingUser.get();
        } else {
            // Auto-create a minimal user for phone login
            user = User.builder()
                    .fullName("User-" + phone.substring(phone.length() - 4))
                    .email("user_" + phone.substring(phone.length() - 4) + "@mechanicfinder.com")
                    .phone(phone)
                    .password(passwordEncoder.encode(phone + "_temp"))
                    .roles(Set.of(Role.ROLE_USER))
                    .phoneVerified(false)
                    .build();
            user = userRepository.save(user);
            isNewUser = true;
            log.info("Auto-created user for phone: {}", maskPhone(phone));
        }

        // Store OTP in entity for persistence (also stored in-memory by OtpService)
        user.setOtp("123456");
        user.setOtpGeneratedAt(LocalDateTime.now());
        user.setLastLoginIp(httpRequest != null ? httpRequest.getRemoteAddr() : null);
        userRepository.save(user);

        // In production, send SMS here via Twilio/AWS SNS
        log.info("============== DEMO OTP ==============");
        log.info("OTP for {} is: 123456", maskPhone(phone));
        log.info("======================================");

        Map<String, Object> response = new HashMap<>();
        response.put("message", "OTP sent successfully to " + maskPhone(phone));
        response.put("phone", maskPhone(phone));
        response.put("expiresIn", 300); // 5 minutes in seconds
        response.put("isNewUser", isNewUser);
        response.put("userId", user.getId());
        // NOTE: In production, NEVER return the actual OTP in response!
        // Only returning for DEMO purposes.
        response.put("demoOtp", "123456");
        return response;
    }

    // ============================
    // VERIFY OTP & LOGIN
    // ============================

    @Transactional
    public AuthResponse verifyOtpAndLogin(OtpVerificationRequest request, HttpServletRequest httpRequest) {
        String phone = normalizePhone(request.getPhone());
        log.info("OTP verification for phone: {}", maskPhone(phone));

        // Validate OTP
        boolean isValid = otpService.validateOtp(phone, request.getOtp());
        if (!isValid) {
            throw new BadRequestException("Invalid or expired OTP. Please request a new one.");
        }

        // Find user by phone
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with phone: " + maskPhone(phone)));

        // Mark phone as verified
        user.setPhoneVerified(true);
        user.setOtp(null);
        user.setOtpGeneratedAt(null);
        user.setLastLoginAt(LocalDateTime.now());
        user.setLastLoginIp(httpRequest != null ? httpRequest.getRemoteAddr() : null);

        // Generate tokens
        String token;
        long expiresIn;

        if (request.isRememberMe()) {
            token = jwtTokenProvider.generateRememberMeToken(user.getEmail(), user.getRoles());
            expiresIn = 604800000L; // 7 days
            log.info("Remember-Me token generated for user: {}", user.getEmail());
        } else {
            token = jwtTokenProvider.generateToken(user.getEmail(), user.getRoles());
            expiresIn = 86400000L; // 24 hours
        }

        String refreshToken = jwtTokenProvider.generateRefreshToken();
        user.setRefreshToken(refreshToken);
        user.setRefreshTokenExpiry(LocalDateTime.now().plusSeconds(
                jwtTokenProvider.getRefreshTokenExpirationMs() / 1000));

        userRepository.save(user);

        log.info("Phone login successful for user: {} (rememberMe: {})", user.getEmail(), request.isRememberMe());

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .user(toDto(user))
                .phoneVerified(true)
                .message("Login successful")
                .build();
    }

    // ============================
    // TOKEN REFRESH
    // ============================

    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BadRequestException("Refresh token is required");
        }

        User user = userRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("Invalid or expired refresh token"));

        if (user.isRefreshTokenExpired()) {
            user.setRefreshToken(null);
            user.setRefreshTokenExpiry(null);
            userRepository.save(user);
            throw new UnauthorizedException("Refresh token has expired. Please login again.");
        }

        // Generate new tokens
        String newToken = jwtTokenProvider.generateToken(user.getEmail(), user.getRoles());
        String newRefreshToken = jwtTokenProvider.generateRefreshToken();

        user.setRefreshToken(newRefreshToken);
        user.setRefreshTokenExpiry(LocalDateTime.now().plusSeconds(
                jwtTokenProvider.getRefreshTokenExpirationMs() / 1000));
        userRepository.save(user);

        log.info("Token refreshed for user: {}", user.getEmail());

        return AuthResponse.builder()
                .token(newToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .user(toDto(user))
                .message("Token refreshed successfully")
                .build();
    }

    // ============================
    // LOGOUT
    // ============================

    @Transactional
    public void logout(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Clear refresh token
        user.setRefreshToken(null);
        user.setRefreshTokenExpiry(null);
        userRepository.save(user);

        log.info("User logged out: {}", email);
    }

    @Transactional
    public void logoutByPhone(String phone) {
        String normalizedPhone = normalizePhone(phone);
        otpService.clearOtp(normalizedPhone);

        userRepository.findByPhone(normalizedPhone).ifPresent(user -> {
            user.setRefreshToken(null);
            user.setRefreshTokenExpiry(null);
            userRepository.save(user);
        });

        log.info("Phone logout for: {}", maskPhone(normalizedPhone));
    }

    // ============================
    // USER QUERIES
    // ============================

    public UserDto getCurrentUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return toDto(user);
    }

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return toDto(user);
    }

    public UserDto getUserByPhone(String phone) {
        User user = userRepository.findByPhone(normalizePhone(phone))
                .orElseThrow(() -> new ResourceNotFoundException("User not found with phone: " + maskPhone(phone)));
        return toDto(user);
    }

    @Transactional
    public UserDto updateUser(Long id, RegisterRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        User savedUser = userRepository.save(user);
        log.info("User updated successfully with id: {}", savedUser.getId());
        return toDto(savedUser);
    }

    @Transactional
    public UserDto updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            user.setAddress(request.getAddress());
        }
        if (request.getProfilePictureUrl() != null) {
            user.setProfilePictureUrl(request.getProfilePictureUrl());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }

        User savedUser = userRepository.save(user);
        log.info("Profile updated for user: {}", email);
        return toDto(savedUser);
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Password changed for user: {}", email);
    }

    // ============================
    // PRIVATE HELPERS
    // ============================

    private UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .address(user.getAddress())
                .profilePictureUrl(user.getProfilePictureUrl())
                .bio(user.getBio())
                .roles(user.getRoles().stream().map(Role::name).collect(Collectors.toSet()))
                .active(user.getActive())
                .createdAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null)
                .build();
    }

    private String normalizePhone(String phone) {
        if (phone == null) return null;
        String cleaned = phone.trim().replaceAll("[^\\d+]", "");
        if (cleaned.startsWith("+")) {
            return cleaned;
        } else if (cleaned.startsWith("00")) {
            return "+" + cleaned.substring(2);
        } else {
            return "+91" + cleaned;
        }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) return "****";
        return phone.substring(0, phone.length() - 4) + "****" +
               phone.substring(phone.length() - 2);
    }
}
