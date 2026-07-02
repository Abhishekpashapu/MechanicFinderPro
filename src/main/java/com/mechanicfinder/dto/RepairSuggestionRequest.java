package com.mechanicfinder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairSuggestionRequest {
    @NotBlank
    private String vehicleType; // BIKE or CAR

    @NotBlank
    private String problemDescription; // User's description of the problem
}
