package com.mechanicfinder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavedVehicleDto {
    private Long id;
    private Long userId;

    @NotBlank(message = "Vehicle type is required")
    @Size(max = 10)
    private String vehicleType;

    @NotBlank(message = "Company name is required")
    @Size(max = 100)
    private String companyName;

    @NotBlank(message = "Model name is required")
    @Size(max = 100)
    private String modelName;

    @Size(max = 100)
    private String variantName;

    @Size(max = 20)
    private String registrationNumber;

    private Boolean isPrimary;
    private String createdAt;
}
