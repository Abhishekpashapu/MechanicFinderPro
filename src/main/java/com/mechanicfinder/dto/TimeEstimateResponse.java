package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeEstimateResponse {
    private Integer estimatedTimeMin; // in minutes
    private Integer estimatedTimeMax; // in minutes
    private String estimatedTimeRange; // human-readable, e.g. "1–2 hours"
    private String difficultyLevel; // EASY, MEDIUM, HARD
    private String note;
}
