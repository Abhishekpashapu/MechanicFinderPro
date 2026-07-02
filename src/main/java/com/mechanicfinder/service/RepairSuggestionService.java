package com.mechanicfinder.service;

import com.mechanicfinder.dto.RepairSuggestionResponse;
import com.mechanicfinder.entity.RepairEstimate;
import com.mechanicfinder.repository.RepairEstimateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI-powered repair suggestion engine.
 * Uses keyword matching + semantic similarity scoring to suggest fixes.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RepairSuggestionService {

    private final RepairEstimateRepository repairEstimateRepository;

    /** Common English stop words to exclude from matching */
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "a", "an", "is", "are", "was", "were", "be", "been",
            "being", "have", "has", "had", "do", "does", "did", "will",
            "would", "could", "should", "may", "might", "shall", "can",
            "need", "dare", "ought", "used", "to", "of", "in", "for",
            "on", "with", "at", "by", "from", "as", "into", "through",
            "during", "before", "after", "above", "below", "my", "your",
            "his", "her", "its", "our", "their", "me", "it", "this",
            "that", "these", "those", "am", "not", "no", "but", "or",
            "and", "if", "so", "than", "too", "very", "just", "about",
            "get", "got", "gotten", "having", "doing", "getting", "car",
            "bike", "i", "please", "help"
    );

    /**
     * Search for repair suggestions matching the problem description.
     * Returns results ranked by confidence score (0.0–1.0).
     */
    public List<RepairSuggestionResponse> suggestFixes(String vehicleType, String problemDescription) {
        List<RepairEstimate> allEstimates = repairEstimateRepository
                .findByVehicleType(vehicleType.toUpperCase());

        if (allEstimates.isEmpty()) {
            log.warn("No repair estimates found for vehicle type: {}", vehicleType);
            return Collections.emptyList();
        }

        // Tokenize user query
        List<String> queryTokens = tokenize(problemDescription);

        // Score each estimate
        List<ScoredResult> scored = new ArrayList<>();
        for (RepairEstimate estimate : allEstimates) {
            double score = calculateScore(estimate, queryTokens, problemDescription);
            if (score > 0.0) {
                scored.add(new ScoredResult(estimate, score));
            }
        }

        // Sort by score descending
        scored.sort((a, b) -> Double.compare(b.score, a.score));

        // Return top N with score normalized
        double maxScore = scored.isEmpty() ? 1.0 : scored.get(0).score;

        return scored.stream()
                .limit(10)
                .map(sr -> toResponse(sr.estimate, sr.score / maxScore))
                .collect(Collectors.toList());
    }

    /**
     * Calculate a confidence score for how well an estimate matches the query.
     * Uses multiple signals combined with weighted scoring.
     */
    private double calculateScore(RepairEstimate estimate, List<String> queryTokens, String rawQuery) {
        double score = 0.0;
        String lowerQuery = rawQuery.toLowerCase().trim();

        // 1. Keyword matching (40% weight)
        String keywords = estimate.getKeywords() != null ? estimate.getKeywords().toLowerCase() : "";
        List<String> keywordList = Arrays.asList(keywords.split(","));
        long keywordMatches = keywordList.stream()
                .filter(kw -> lowerQuery.contains(kw.trim()) || 
                               queryTokens.stream().anyMatch(t -> kw.trim().contains(t) || t.contains(kw.trim())))
                .count();
        double keywordScore = keywordList.isEmpty() ? 0 : (double) keywordMatches / keywordList.size();
        score += keywordScore * 0.40;

        // 2. Problem description match (30% weight)
        String description = estimate.getProblemDescription().toLowerCase();
        long descTokenMatches = queryTokens.stream()
                .filter(token -> description.contains(token))
                .count();
        double descScore = queryTokens.isEmpty() ? 0 : (double) descTokenMatches / queryTokens.size();
        score += descScore * 0.30;

        // 3. Category match (20% weight)
        String category = estimate.getProblemCategory().toLowerCase();
        long catMatches = queryTokens.stream()
                .filter(token -> category.contains(token))
                .count();
        double catScore = queryTokens.isEmpty() ? 0 : (double) catMatches / queryTokens.size();
        score += catScore * 0.20;

        // 4. Common rating boost (10% weight)
        score += (estimate.getCommonRating() != null ? estimate.getCommonRating() : 0.5) * 0.10;

        return score;
    }

    /** Tokenize text into clean lowercase tokens */
    private List<String> tokenize(String text) {
        if (text == null || text.isBlank()) return Collections.emptyList();
        return Arrays.stream(text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")
                .split("\\s+"))
                .filter(t -> t.length() > 1)
                .filter(t -> !STOP_WORDS.contains(t))
                .collect(Collectors.toList());
    }

    private RepairSuggestionResponse toResponse(RepairEstimate e, double confidence) {
        return RepairSuggestionResponse.builder()
                .id(e.getId())
                .vehicleType(e.getVehicleType())
                .problemCategory(e.getProblemCategory())
                .problemDescription(e.getProblemDescription())
                .suggestedFix(e.getSuggestedFix())
                .estimatedCostMin(e.getEstimatedCostMin())
                .estimatedCostMax(e.getEstimatedCostMax())
                .estimatedTimeMin(e.getEstimatedTimeMin())
                .estimatedTimeMax(e.getEstimatedTimeMax())
                .difficultyLevel(e.getDifficultyLevel())
                .confidenceScore(Math.min(1.0, confidence))
                .requiredParts(e.getRequiredParts())
                .build();
    }

    /** Helper class for scored results */
    private record ScoredResult(RepairEstimate estimate, double score) {}
}
