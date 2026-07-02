package com.mechanicfinder.service;

import com.mechanicfinder.dto.CostEstimateResponse;
import com.mechanicfinder.dto.RepairSuggestionResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Estimates repair costs based on the matched repair suggestion.
 */
@Service
public class CostEstimationService {

    /**
     * Estimate cost from a matched repair suggestion.
     */
    public CostEstimateResponse estimateCost(RepairSuggestionResponse suggestion) {
        if (suggestion == null) {
            return CostEstimateResponse.builder()
                    .estimatedCostMin(BigDecimal.ZERO)
                    .estimatedCostMax(BigDecimal.ZERO)
                    .estimatedCostAverage(BigDecimal.ZERO)
                    .currency("INR")
                    .priceRange("Unknown")
                    .note("Could not estimate cost. Please consult a mechanic for a quote.")
                    .build();
        }

        BigDecimal min = suggestion.getEstimatedCostMin() != null
                ? suggestion.getEstimatedCostMin() : BigDecimal.ZERO;
        BigDecimal max = suggestion.getEstimatedCostMax() != null
                ? suggestion.getEstimatedCostMax() : BigDecimal.ZERO;
        BigDecimal avg = min.add(max).divide(BigDecimal.valueOf(2), RoundingMode.HALF_UP);

        String priceRange = classifyPriceRange(avg);
        String note = buildCostNote(suggestion.getDifficultyLevel(), priceRange);

        return CostEstimateResponse.builder()
                .estimatedCostMin(min)
                .estimatedCostMax(max)
                .estimatedCostAverage(avg)
                .currency("INR")
                .priceRange(priceRange)
                .note(note)
                .build();
    }

    private String classifyPriceRange(BigDecimal avg) {
        double val = avg.doubleValue();
        if (val <= 500) return "Economy";
        if (val <= 2000) return "Standard";
        if (val <= 8000) return "Premium";
        return "Specialist";
    }

    private String buildCostNote(String difficulty, String priceRange) {
        StringBuilder sb = new StringBuilder();
        sb.append("This is a ").append(priceRange != null ? priceRange.toLowerCase() : "standard")
          .append("-tier repair");
        if (difficulty != null) {
            sb.append(" with ").append(difficulty.toLowerCase()).append(" difficulty");
        }
        sb.append(". Prices may vary by location and mechanic.");
        return sb.toString();
    }
}
