package com.mechanicfinder.service;

import com.mechanicfinder.dto.MechanicRecommendationResponse;
import com.mechanicfinder.entity.Mechanic;
import com.mechanicfinder.repository.MechanicRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Recommends mechanics based on weighted scoring:
 * - Rating (70% weight)
 * - Distance (30% weight, closer = better)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MechanicRecommendationService {

    private final MechanicRepository mechanicRepository;

    /** Haversine earth radius in km */
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Recommend mechanics near a location, sorted by weighted score.
     *
     * @param vehicleType BIKE or CAR (for specialty filtering)
     * @param latitude user latitude
     * @param longitude user longitude
     * @param maxResults max mechanics to return
     * @param radiusKm search radius in km
     */
    public List<MechanicRecommendationResponse> recommendMechanics(
            String vehicleType,
            Double latitude,
            Double longitude,
            int maxResults,
            double radiusKm) {

        List<Mechanic> allMechanics = mechanicRepository.findAll();

        if (allMechanics.isEmpty()) {
            log.warn("No mechanics found in the database");
            return Collections.emptyList();
        }

        // Score each mechanic
        List<ScoredMechanic> scored = new ArrayList<>();
        for (Mechanic m : allMechanics) {
            // Filter by vehicle type specialty
            if (vehicleType != null && !matchesSpecialty(m, vehicleType)) {
                continue;
            }

            double distance = calculateDistance(latitude, longitude,
                    m.getLatitude(), m.getLongitude());

            // Skip if outside search radius
            if (distance > radiusKm) continue;

            double score = calculateScore(m, distance);
            String reason = buildRecommendationReason(m, distance, score);

            scored.add(new ScoredMechanic(m, distance, score, reason));
        }

        // Sort by score descending
        scored.sort((a, b) -> Double.compare(b.score, a.score));

        return scored.stream()
                .limit(maxResults)
                .map(sm -> toResponse(sm.mechanic, sm.distanceKm, sm.score, sm.reason))
                .collect(Collectors.toList());
    }

    /**
     * Calculate weighted score for a mechanic.
     * Rating: 70% weight, Distance: 30% weight.
     */
    private double calculateScore(Mechanic mechanic, double distanceKm) {
        double ratingScore = mechanic.getAverageRating() != null
                ? mechanic.getAverageRating() / 5.0  // Normalize to 0–1
                : 0.0;

        // Distance score: closer = higher. 0km → 1.0, 50km+ → 0.0
        double distanceScore = Math.max(0, 1.0 - (distanceKm / 50.0));

        // Review count boost: more reviews = more reliable
        double reviewBoost = mechanic.getTotalReviews() != null
                ? Math.min(0.1, mechanic.getTotalReviews() * 0.001)
                : 0.0;

        return (ratingScore * 0.70) + (distanceScore * 0.30) + reviewBoost;
    }

    private boolean matchesSpecialty(Mechanic mechanic, String vehicleType) {
        if (mechanic.getSpecialty() == null) return true; // No specialty = open to all
        String spec = mechanic.getSpecialty().toLowerCase();
        if ("bike".equalsIgnoreCase(vehicleType)) {
            return spec.contains("bike") || spec.contains("motorcycle") || spec.contains("two") || spec.contains("all");
        }
        if ("car".equalsIgnoreCase(vehicleType)) {
            return spec.contains("car") || spec.contains("auto") || spec.contains("four") || spec.contains("all");
        }
        return true;
    }

    private String buildRecommendationReason(Mechanic m, double distance, double score) {
        List<String> reasons = new ArrayList<>();

        if (m.getAverageRating() != null && m.getAverageRating() >= 4.5) {
            reasons.add("Top-rated mechanic (" + m.getAverageRating() + "⭐)");
        } else if (m.getAverageRating() != null && m.getAverageRating() >= 4.0) {
            reasons.add("Highly rated (" + m.getAverageRating() + "⭐)");
        }

        if (distance < 2.0) {
            reasons.add("Very close to your location (" + String.format("%.1f", distance) + " km)");
        } else if (distance < 5.0) {
            reasons.add("Nearby (" + String.format("%.1f", distance) + " km)");
        }

        if (m.getTotalReviews() != null && m.getTotalReviews() > 50) {
            reasons.add("Trusted by " + m.getTotalReviews() + "+ customers");
        } else if (m.getTotalReviews() != null && m.getTotalReviews() > 10) {
            reasons.add("" + m.getTotalReviews() + " customer reviews");
        }

        if (m.getExperienceYears() != null && m.getExperienceYears() >= 10) {
            reasons.add(m.getExperienceYears() + "+ years experience");
        }

        if (reasons.isEmpty()) {
            reasons.add("Available mechanic near you");
        }

        return String.join(" · ", reasons);
    }

    /**
     * Haversine distance calculation.
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        if (lat1 == 0 && lon1 == 0) return Double.MAX_VALUE; // No user location
        if (lat2 == 0 && lon2 == 0) return Double.MAX_VALUE; // No mechanic location

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    private MechanicRecommendationResponse toResponse(Mechanic m, double distance, double score, String reason) {
        return MechanicRecommendationResponse.builder()
                .id(m.getId())
                .shopName(m.getShopName())
                .ownerName(m.getOwnerName())
                .specialty(m.getSpecialty())
                .address(m.getAddress())
                .city(m.getCity())
                .phone(m.getPhone())
                .rating(m.getAverageRating())
                .reviewCount(m.getTotalReviews() != null ? m.getTotalReviews().longValue() : 0L)
                .distanceKm(Math.round(distance * 10.0) / 10.0)
                .score(Math.round(score * 100.0) / 100.0)
                .recommendationReason(reason)
                .build();
    }

    private record ScoredMechanic(Mechanic mechanic, double distanceKm, double score, String reason) {}
}
