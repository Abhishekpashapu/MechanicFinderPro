package com.mechanicfinder.controller;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.service.AiRecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Recommendations", description = "AI-powered repair suggestions, cost/time estimation, and mechanic recommendations")
public class AiRecommendationController {

    private final AiRecommendationService aiRecommendationService;

    // =========================================================================
    // FULL AI RECOMMENDATION (all-in-one)
    // =========================================================================

    @PostMapping("/recommend")
    @Operation(summary = "Full AI recommendation",
               description = "Get repair suggestions + cost + time + mechanic recommendations in one call")
    public ResponseEntity<AiRecommendationResponse> getFullRecommendation(
            @Valid @RequestBody AiRecommendationRequest request) {
        return ResponseEntity.ok(aiRecommendationService.getFullRecommendation(request));
    }

    // =========================================================================
    // REPAIR SUGGESTIONS ONLY
    // =========================================================================

    @GetMapping("/suggestions")
    @Operation(summary = "Get repair suggestions",
               description = "Suggest common fixes for a vehicle problem description")
    public ResponseEntity<List<RepairSuggestionResponse>> getSuggestions(
            @RequestParam String vehicleType,
            @RequestParam String problem) {
        return ResponseEntity.ok(aiRecommendationService.getSuggestions(vehicleType, problem));
    }

    // =========================================================================
    // COST ESTIMATE ONLY
    // =========================================================================

    @GetMapping("/cost-estimate")
    @Operation(summary = "Get cost estimate",
               description = "Estimate repair cost range for a problem")
    public ResponseEntity<CostEstimateResponse> getCostEstimate(
            @RequestParam String vehicleType,
            @RequestParam String problem) {
        return ResponseEntity.ok(aiRecommendationService.getCostEstimate(vehicleType, problem));
    }

    // =========================================================================
    // TIME ESTIMATE ONLY
    // =========================================================================

    @GetMapping("/time-estimate")
    @Operation(summary = "Get time estimate",
               description = "Estimate repair time range for a problem")
    public ResponseEntity<TimeEstimateResponse> getTimeEstimate(
            @RequestParam String vehicleType,
            @RequestParam String problem) {
        return ResponseEntity.ok(aiRecommendationService.getTimeEstimate(vehicleType, problem));
    }

    // =========================================================================
    // MECHANIC RECOMMENDATIONS
    // =========================================================================

    @GetMapping("/mechanic-recommendations")
    @Operation(summary = "Get mechanic recommendations",
               description = "Recommend mechanics based on rating and distance")
    public ResponseEntity<List<MechanicRecommendationResponse>> getMechanicRecommendations(
            @RequestParam String vehicleType,
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5") int maxResults) {
        return ResponseEntity.ok(aiRecommendationService.getMechanicRecommendations(
                vehicleType, lat, lng, maxResults));
    }
}
