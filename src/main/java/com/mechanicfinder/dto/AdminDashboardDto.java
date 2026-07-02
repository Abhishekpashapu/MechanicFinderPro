package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDto {
    // Stats cards
    private long totalUsers;
    private long totalMechanics;
    private long totalBookings;
    private long totalReviews;
    private long newUsersThisMonth;
    private long newBookingsThisMonth;
    private long pendingBookings;
    private long activeMechanics;

    // Charts data
    private List<ChartDataPoint> bookingsOverTime;
    private List<ChartDataPoint> userGrowth;
    private List<MechanicStats> topMechanics;
    private Map<String, Long> bookingsByStatus;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChartDataPoint {
        private String label;
        private long value;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MechanicStats {
        private Long id;
        private String shopName;
        private long bookingCount;
        private double averageRating;
    }
}
