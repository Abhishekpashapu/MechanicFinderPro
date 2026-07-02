package com.mechanicfinder.security;

import com.mechanicfinder.entity.Role;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JwtTokenProvider {

    private final SecretKey jwtSecret;
    private final long jwtExpirationMs;
    private final long rememberMeExpirationMs;
    private final long refreshTokenExpirationMs;
    private final SecureRandom secureRandom;

    public JwtTokenProvider(
            @Value("${jwt.secret:MechanicFinderProSecretKey2024VeryLongAndSecureRandomString!}") String jwtSecretStr,
            @Value("${jwt.expiration:86400000}") long jwtExpirationMs,
            @Value("${jwt.remember-me.expiration:604800000}") long rememberMeExpirationMs,
            @Value("${jwt.refresh.expiration:2592000000}") long refreshTokenExpirationMs) {
        // Ensure the secret key is at least 256 bits for HMAC-SHA256
        byte[] keyBytes = jwtSecretStr.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            // Pad the key to meet minimum length requirement
            byte[] paddedKey = new byte[32];
            System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 32));
            keyBytes = paddedKey;
            log.warn("JWT secret key is too short (< 256 bits). Key has been padded. Use a longer secret in production.");
        }
        this.jwtSecret = Keys.hmacShaKeyFor(keyBytes);
        this.jwtExpirationMs = jwtExpirationMs;
        this.rememberMeExpirationMs = rememberMeExpirationMs;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generate a standard JWT token (24h expiry by default).
     */
    public String generateToken(String email, Set<Role> roles) {
        return buildToken(email, roles, jwtExpirationMs);
    }

    /**
     * Generate a JWT token with extended expiry for "Remember Me" (7 days by default).
     */
    public String generateRememberMeToken(String email, Set<Role> roles) {
        log.info("Generating Remember-Me token for user: {}", email);
        return buildToken(email, roles, rememberMeExpirationMs);
    }

    /**
     * Internal token builder.
     */
    private String buildToken(String email, Set<Role> roles, long expirationMs) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        // Use Set.of() for immutability; convert role enums to their string names
        String rolesStr = roles.stream()
                .map(Role::name)
                .collect(Collectors.joining(","));

        return Jwts.builder()
                .subject(email)
                .claim("roles", rolesStr)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(jwtSecret, Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Generate a cryptographically secure refresh token.
     */
    public String generateRefreshToken() {
        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    /**
     * Get refresh token expiry timestamp.
     */
    public long getRefreshTokenExpirationMs() {
        return refreshTokenExpirationMs;
    }

    /**
     * Get the expiry date for a remember-me token.
     */
    public Date getRememberMeExpiryDate() {
        return new Date(System.currentTimeMillis() + rememberMeExpirationMs);
    }

    /**
     * Extract the email (subject) from a JWT token.
     */
    public String getEmailFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(jwtSecret)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException ex) {
            log.error("Failed to extract email from JWT: {}", ex.getMessage());
            throw new JwtException("Invalid JWT token: " + ex.getMessage());
        }
    }

    /**
     * Validate a JWT token.
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(jwtSecret)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            log.error("Invalid JWT token: {}", ex.getMessage());
            return false;
        }
    }

    /**
     * Get the expiration claim from a token.
     */
    public Date getExpirationFromToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(jwtSecret)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return claims.getExpiration();
        } catch (JwtException | IllegalArgumentException ex) {
            log.error("Failed to extract expiration from JWT: {}", ex.getMessage());
            throw new JwtException("Invalid JWT token: " + ex.getMessage());
        }
    }

    /**
     * Check if a token is close to expiry (within 1 hour).
     */
    public boolean isTokenExpiringSoon(String token) {
        Date expiration = getExpirationFromToken(token);
        long oneHourMs = 3600000;
        long remaining = expiration.getTime() - System.currentTimeMillis();
        return remaining > 0 && remaining < oneHourMs;
    }
}
