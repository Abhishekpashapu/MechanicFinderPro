package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MechanicRecommendationResponse {
    private Long id;
    private String shopName;
    private String ownerName;
    private String specialty;
    private String address;
    private String city;
    private String phone;
    private Double rating;
    private Long reviewCount;
    private Double distanceKm;
    private Double score; // weighted recommendation score
    private String recommendationReason; // why this mechanic is recommended
}
