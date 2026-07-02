package com.mechanicfinder.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_phone", columnList = "phone"),
        @Index(name = "idx_user_refresh_token", columnList = "refreshToken")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"password", "refreshToken", "bookings"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(nullable = false)
    private String password;

    @Column(length = 500)
    private String address;

    @Column(length = 255)
    private String profilePictureUrl;

    @Column(length = 500)
    private String bio;

    // ========== OTP & Phone Login Fields ==========

    @Column(length = 6)
    private String otp;

    private LocalDateTime otpGeneratedAt;

    @Column(nullable = false)
    @Builder.Default
    private Boolean phoneVerified = false;

    // ========== Session / Remember Me Fields ==========

    @Column(length = 512)
    private String refreshToken;

    private LocalDateTime refreshTokenExpiry;

    private LocalDateTime lastLoginAt;

    @Column(length = 45)
    private String lastLoginIp;

    // ================================================

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 20)
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @LastModifiedDate
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "user", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH, CascadeType.DETACH}, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Booking> bookings = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        if (active == null) active = true;
        if (phoneVerified == null) phoneVerified = false;
    }

    /**
     * Checks if the stored OTP has expired (5 minute validity).
     */
    public boolean isOtpExpired() {
        if (otpGeneratedAt == null) return true;
        return otpGeneratedAt.plusMinutes(5).isBefore(LocalDateTime.now());
    }

    /**
     * Checks if the refresh token has expired.
     */
    public boolean isRefreshTokenExpired() {
        if (refreshTokenExpiry == null) return true;
        return refreshTokenExpiry.isBefore(LocalDateTime.now());
    }
}
