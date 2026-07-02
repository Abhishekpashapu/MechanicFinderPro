package com.mechanicfinder.service;

import com.mechanicfinder.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Orchestrator service that ties together:
 * - Repair suggestions (what's wrong + how to fix)
 * - Cost estimation (how much it'll cost)
 * - Time estimation (how long it'll take)
 * - Mechanic recommendations (who to go to)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiRecommendationService {

    private final RepairSuggestionService repairSuggestionService;
    private final CostEstimationService costEstimationService;
    private final TimeEstimationService timeEstimationService;
    private final MechanicRecommendationService mechanicRecommendationService;

    /**
     * Full AI recommendation: suggest fixes + estimate cost/time + recommend mechanics.
     */
    public AiRecommendationResponse getFullRecommendation(AiRecommendationRequest request) {
        String vehicleType = request.getVehicleType().toUpperCase();
        String problem = request.getProblemDescription().trim();

        // 1. Get repair suggestions
        List<RepairSuggestionResponse> suggestions = repairSuggestionService
                .suggestFixes(vehicleType, problem);

        RepairSuggestionResponse bestMatch = suggestions.isEmpty() ? null : suggestions.get(0);

        // 2. Estimate cost
        CostEstimateResponse costEstimate = costEstimationService.estimateCost(bestMatch);

        // 3. Estimate time
        TimeEstimateResponse timeEstimate = timeEstimationService.estimateTime(bestMatch);

        // 4. Recommend mechanics
        List<MechanicRecommendationResponse> mechanics = Collections.emptyList();
        if (request.getUserLatitude() != null && request.getUserLongitude() != null) {
            int maxMechs = request.getMaxMechanics() != null ? request.getMaxMechanics() : 5;
            mechanics = mechanicRecommendationService.recommendMechanics(
                    vehicleType,
                    request.getUserLatitude(),
                    request.getUserLongitude(),
                    maxMechs,
                    50.0 // 50km search radius
            );
        }

        boolean hasMatch = bestMatch != null;

        return AiRecommendationResponse.builder()
                .vehicleType(vehicleType)
                .problemDescription(problem)
                .bestMatch(bestMatch)
                .allSuggestions(suggestions)
                .costEstimate(costEstimate)
                .timeEstimate(timeEstimate)
                .recommendedMechanics(mechanics)
                .hasMatch(hasMatch)
                .fallbackMessage(hasMatch ? null :
                        "No exact match found for \"" + problem + "\". " +
                        "Please try describing the problem differently or consult a mechanic directly.")
                .build();
    }

    /**
     * Get repair suggestions only.
     */
    public List<RepairSuggestionResponse> getSuggestions(String vehicleType, String problemDescription) {
        return repairSuggestionService.suggestFixes(vehicleType, problemDescription);
    }

    /**
     * Get cost + time estimate for a specific problem.
     */
    public CostEstimateResponse getCostEstimate(String vehicleType, String problemDescription) {
        List<RepairSuggestionResponse> suggestions = repairSuggestionService
                .suggestFixes(vehicleType, problemDescription);
        RepairSuggestionResponse best = suggestions.isEmpty() ? null : suggestions.get(0);
        return costEstimationService.estimateCost(best);
    }

    /**
     * Get time estimate for a specific problem.
     */
    public TimeEstimateResponse getTimeEstimate(String vehicleType, String problemDescription) {
        List<RepairSuggestionResponse> suggestions = repairSuggestionService
                .suggestFixes(vehicleType, problemDescription);
        RepairSuggestionResponse best = suggestions.isEmpty() ? null : suggestions.get(0);
        return timeEstimationService.estimateTime(best);
    }

    /**
     * Get mechanic recommendations.
     */
    public List<MechanicRecommendationResponse> getMechanicRecommendations(
            String vehicleType, Double lat, Double lng, int maxResults) {
        if (lat == null || lng == null) return Collections.emptyList();
        return mechanicRecommendationService.recommendMechanics(
                vehicleType, lat, lng, maxResults, 50.0);
    }
}
