package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MechanicDto {
    private Long id;
    private String shopName;
    private String ownerName;
    private String email;
    private String phone;
    private String alternatePhone;
    private String specialty;
    private String vehicleType; // BIKE, CAR, or BOTH
    private String city;
    private String state;
    private String pincode;
    private String address;
    private String landmark;
    private Double latitude;
    private Double longitude;
    private String description;
    private String shopImageUrl;
    private Double averageRating;
    private Integer totalReviews;
    private Boolean available;
    private Boolean verified;
    private String workingHoursStart;
    private String workingHoursEnd;
    private String servicesOffered;
    private Integer experienceYears;
    private Boolean homeServiceAvailable;
    private Boolean active;
    private String createdAt;
}
