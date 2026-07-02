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
public class AiRecommendationResponse {
    private String vehicleType;
    private String problemDescription;

    // Best match suggestion
    private RepairSuggestionResponse bestMatch;

    // All matching suggestions (ranked by confidence)
    private List<RepairSuggestionResponse> allSuggestions;

    // Cost & time for the best match
    private CostEstimateResponse costEstimate;
    private TimeEstimateResponse timeEstimate;

    // Mechanic recommendations
    private List<MechanicRecommendationResponse> recommendedMechanics;

    // Fallback if no match found
    private boolean hasMatch;
    private String fallbackMessage;
}
