package com.mechanicfinder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiRecommendationRequest {
    @NotBlank
    private String vehicleType; // BIKE or CAR

    @NotBlank
    private String problemDescription;

    private Double userLatitude; // for mechanic distance scoring
    private Double userLongitude;

    private Integer maxMechanics; // max mechanics to recommend (default 5)
}
