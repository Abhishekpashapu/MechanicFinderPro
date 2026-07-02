package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NearbyMechanicDto {
    private String placeId;
    private String name;
    private String address;
    private Double latitude;
    private Double longitude;
    private Double rating;
    private Integer totalRatings;
    private Boolean openNow;
    private String phone;
    private String photoUrl;
    private String photoRef;
    private String[] weekdayTexts;
    private String distance;       // human-readable distance, e.g. "1.2 km"
    private Double distanceMeters; // raw distance in meters
    private String website;
    private String directionsUrl;
}
