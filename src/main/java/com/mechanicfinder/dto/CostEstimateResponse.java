package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostEstimateResponse {
    private BigDecimal estimatedCostMin;
    private BigDecimal estimatedCostMax;
    private BigDecimal estimatedCostAverage;
    private String currency; // INR
    private String priceRange; // e.g. "Economy", "Standard", "Premium"
    private String note;
}
