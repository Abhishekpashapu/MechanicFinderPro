package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BikeCommonProblemDto {
    private Long id;
    private Long variantId;
    private String problemName;
    private String description;
    private String severity;
    private Double estimatedCost;
    private Boolean isActive;
}
