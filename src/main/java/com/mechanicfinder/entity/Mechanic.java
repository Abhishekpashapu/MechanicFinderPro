package com.mechanicfinder.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "mechanics", indexes = {
        @Index(name = "idx_mechanic_specialty", columnList = "specialty"),
        @Index(name = "idx_mechanic_location", columnList = "city,state"),
        @Index(name = "idx_mechanic_rating", columnList = "averageRating"),
        @Index(name = "idx_mechanic_vehicle_type", columnList = "vehicleType")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"bookings", "reviews", "services", "availability"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Mechanic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, length = 100)
    private String shopName;

    @Column(nullable = false, length = 100)
    private String ownerName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 15)
    private String phone;

    @Column(length = 100)
    private String alternatePhone;

    @Column(nullable = false, length = 100)
    private String specialty;

    @Column(name = "vehicle_type", nullable = false, length = 10)
    @Builder.Default
    private String vehicleType = "BOTH"; // BIKE, CAR, or BOTH

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(length = 100)
    private String pincode;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(length = 255)
    private String landmark;

    @Column(nullable = false)
    @Builder.Default
    private Double latitude = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Double longitude = 0.0;

    @Column(length = 500)
    private String description;

    @Column(length = 255)
    private String shopImageUrl;

    @Column(nullable = false)
    @Builder.Default
    private Double averageRating = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Integer totalReviews = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean available = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean verified = false;

    @Column(length = 50)
    private String workingHoursStart;

    @Column(length = 50)
    private String workingHoursEnd;

    @Column(length = 100)
    private String servicesOffered;

    @Column(nullable = false)
    @Builder.Default
    private Integer experienceYears = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean homeServiceAvailable = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @LastModifiedDate
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "mechanic", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Booking> bookings = new HashSet<>();

    @OneToMany(mappedBy = "mechanic", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Review> reviews = new HashSet<>();

    @OneToMany(mappedBy = "mechanic", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<MechanicServiceItem> services = new ArrayList<>();

    @OneToMany(mappedBy = "mechanic", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<MechanicAvailability> availability = new ArrayList<>();
}
