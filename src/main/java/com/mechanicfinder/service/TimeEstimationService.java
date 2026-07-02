package com.mechanicfinder.service;

import com.mechanicfinder.dto.RepairSuggestionResponse;
import com.mechanicfinder.dto.TimeEstimateResponse;
import org.springframework.stereotype.Service;

/**
 * Estimates repair time based on the matched repair suggestion.
 */
@Service
public class TimeEstimationService {

    /**
     * Estimate repair time from a matched suggestion.
     */
    public TimeEstimateResponse estimateTime(RepairSuggestionResponse suggestion) {
        if (suggestion == null) {
            return TimeEstimateResponse.builder()
                    .estimatedTimeMin(0)
                    .estimatedTimeMax(0)
                    .estimatedTimeRange("Unknown")
                    .difficultyLevel("Unknown")
                    .note("Could not estimate time. Please consult a mechanic.")
                    .build();
        }

        int min = suggestion.getEstimatedTimeMin() != null ? suggestion.getEstimatedTimeMin() : 0;
        int max = suggestion.getEstimatedTimeMax() != null ? suggestion.getEstimatedTimeMax() : 0;
        String range = formatTimeRange(min, max);
        String diff = suggestion.getDifficultyLevel() != null ? suggestion.getDifficultyLevel() : "Unknown";
        String note = buildTimeNote(min, max, diff);

        return TimeEstimateResponse.builder()
                .estimatedTimeMin(min)
                .estimatedTimeMax(max)
                .estimatedTimeRange(range)
                .difficultyLevel(diff)
                .note(note)
                .build();
    }

    private String formatTimeRange(int minMinutes, int maxMinutes) {
        if (minMinutes <= 0 && maxMinutes <= 0) return "Unknown";
        if (minMinutes == maxMinutes) return formatSingleTime(minMinutes);

        String minStr = formatSingleTime(minMinutes);
        String maxStr = formatSingleTime(maxMinutes);
        return minStr + " – " + maxStr;
    }

    private String formatSingleTime(int minutes) {
        if (minutes < 60) return minutes + " min";
        int hours = minutes / 60;
        int mins = minutes % 60;
        if (mins == 0) return hours + " hour" + (hours > 1 ? "s" : "");
        return hours + "h " + mins + "m";
    }

    private String buildTimeNote(int min, int max, String difficulty) {
        StringBuilder sb = new StringBuilder();
        sb.append("Estimated repair time: ").append(formatTimeRange(min, max));
        if (difficulty != null && !difficulty.equals("Unknown")) {
            sb.append(". Difficulty: ").append(difficulty.toLowerCase());
        }
        sb.append(". Actual time may vary based on parts availability and shop workload.");
        return sb.toString();
    }
}
