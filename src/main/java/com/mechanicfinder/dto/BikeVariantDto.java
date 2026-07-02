package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BikeVariantDto {
    private Long id;
    private Long modelId;
    private String modelName;
    private String companyName;
    private String fuelType;
    private Integer year;
    private Boolean isActive;
}
