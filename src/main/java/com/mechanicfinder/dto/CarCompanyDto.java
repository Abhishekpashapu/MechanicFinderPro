package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarCompanyDto {
    private Long id;
    private String name;
    private String slug;
    private String logoUrl;
    private Boolean isActive;
    private long modelCount;
}
