package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MechanicDetailDto {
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
    private Boolean openNow;
    private String distance;
    private String directionsUrl;
    private List<MechanicServiceItemDto> services;
    private List<MechanicAvailabilityDto> availability;
    private List<ReviewDto> recentReviews;
    private String createdAt;
}
