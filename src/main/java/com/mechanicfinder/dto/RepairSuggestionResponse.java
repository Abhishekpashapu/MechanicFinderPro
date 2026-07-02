package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairSuggestionResponse {
    private Long id;
    private String vehicleType;
    private String problemCategory;
    private String problemDescription;
    private String suggestedFix;
    private BigDecimal estimatedCostMin;
    private BigDecimal estimatedCostMax;
    private Integer estimatedTimeMin;
    private Integer estimatedTimeMax;
    private String difficultyLevel;
    private Double confidenceScore; // 0.0–1.0 how well this matches the query
    private String requiredParts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AiRecommendationResult {
        private List<RepairSuggestionResponse> suggestedFixes;
        private CostEstimateResponse costEstimate;
        private TimeEstimateResponse timeEstimate;
        private List<MechanicRecommendationResponse> recommendedMechanics;
    }
}
