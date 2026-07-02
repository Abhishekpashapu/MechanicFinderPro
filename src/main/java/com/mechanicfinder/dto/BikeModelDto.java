package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BikeModelDto {
    private Long id;
    private Long companyId;
    private String companyName;
    private String name;
    private String slug;
    private Boolean isActive;
    private long variantCount;
}
