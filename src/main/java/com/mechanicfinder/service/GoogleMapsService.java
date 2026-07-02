package com.mechanicfinder.service;

import com.mechanicfinder.dto.NearbyMechanicDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service that integrates with Google Maps APIs (Places Nearby Search,
 * Place Details, and Directions) to find nearby mechanics.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleMapsService {

    private final RestTemplate restTemplate;

    @Value("${google.maps.api.key}")
    private String apiKey;

    @Value("${google.maps.api.base-url}")
    private String baseUrl;

    private static final double EARTH_RADIUS_METERS = 6_371_000;

    /**
     * Find nearby mechanics (car repair shops) using Google Places API.
     *
     * @param lat    user's current latitude
     * @param lng    user's current longitude
     * @param radius search radius in meters (default 5000)
     * @return list of nearby mechanic places with enriched details
     */
    public List<NearbyMechanicDto> findNearbyMechanics(double lat, double lng, int radius) {
        if (apiKey == null || apiKey.isBlank() || "AIzaSyDemoKey123456789".equals(apiKey)) {
            log.warn("Google Maps API key not configured. Using demo/mock data.");
            return getDemoNearbyMechanics(lat, lng);
        }

        try {
            // Step 1: Nearby Search for car repair / mechanics
            String nearbyUrl = String.format(
                    "%s/place/nearbysearch/json?location=%f,%f&radius=%d&type=car_repair&keyword=mechanic&key=%s",
                    baseUrl, lat, lng, radius, apiKey
            );

            log.debug("Calling Google Places Nearby Search: {}", nearbyUrl.replace(apiKey, "***"));
            Map<String, Object> nearbyResponse = restTemplate.getForObject(nearbyUrl, Map.class);

            if (nearbyResponse == null || !"OK".equals(nearbyResponse.get("status"))) {
                String status = nearbyResponse != null ? (String) nearbyResponse.get("status") : "null";
                log.warn("Google Places API returned status: {}", status);
                return getDemoNearbyMechanics(lat, lng);
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> results = (List<Map<String, Object>>) nearbyResponse.get("results");
            if (results == null || results.isEmpty()) {
                log.info("No nearby mechanics found via Google Places");
                return getDemoNearbyMechanics(lat, lng);
            }

            // Step 2: For each result, get place details (phone, hours, photo)
            List<NearbyMechanicDto> mechanics = results.stream()
                    .map(place -> enrichPlaceDetails(place, lat, lng))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            // Sort by distance (closest first)
            mechanics.sort(Comparator.comparingDouble(
                    m -> m.getDistanceMeters() != null ? m.getDistanceMeters() : Double.MAX_VALUE
            ));

            log.info("Found {} nearby mechanics via Google Places", mechanics.size());
            return mechanics;

        } catch (Exception e) {
            log.error("Error calling Google Places API: {}", e.getMessage());
            return getDemoNearbyMechanics(lat, lng);
        }
    }

    /**
     * Enrich a nearby search result with detailed place information.
     */
    @SuppressWarnings("unchecked")
    private NearbyMechanicDto enrichPlaceDetails(Map<String, Object> place, double userLat, double userLng) {
        try {
            String placeId = (String) place.get("place_id");
            String name = (String) place.get("name");
            String vicinity = (String) place.get("vicinity");

            // Geometry
            Map<String, Object> geometry = (Map<String, Object>) place.get("geometry");
            Map<String, Object> location = (Map<String, Object>) geometry.get("location");
            double placeLat = ((Number) location.get("lat")).doubleValue();
            double placeLng = ((Number) location.get("lng")).doubleValue();

            // Rating
            Number ratingNum = (Number) place.get("rating");
            Double rating = ratingNum != null ? ratingNum.doubleValue() : null;

            // Total ratings
            Number userRatingsTotal = (Number) place.get("user_ratings_total");
            Integer totalRatings = userRatingsTotal != null ? userRatingsTotal.intValue() : null;

            // Open now
            Map<String, Object> openingHours = (Map<String, Object>) place.get("opening_hours");
            Boolean openNow = openingHours != null ? (Boolean) openingHours.get("open_now") : null;

            // Distance
            double distanceMeters = haversineDistance(userLat, userLng, placeLat, placeLng);
            String distance = formatDistance(distanceMeters);

            // Photos
            List<Map<String, Object>> photos = (List<Map<String, Object>>) place.get("photos");
            String photoRef = null;
            String photoUrl = null;
            if (photos != null && !photos.isEmpty()) {
                photoRef = (String) photos.get(0).get("photo_reference");
                photoUrl = String.format("%s/place/photo?maxwidth=400&photo_reference=%s&key=%s",
                        baseUrl, photoRef, apiKey);
            }

            // Directions URL (standard Google Maps URL)
            String directionsUrl = String.format(
                    "https://www.google.com/maps/dir/?api=1&origin=%f,%f&destination=%f,%f&travelmode=driving",
                    userLat, userLng, placeLat, placeLng
            );

            // Step 3: Get detailed place info (phone, website, hours)
            String detailUrl = String.format(
                    "%s/place/details/json?place_id=%s&fields=name,formatted_phone_number,international_phone_number,website,opening_hours/weekday_text&key=%s",
                    baseUrl, placeId, apiKey
            );

            String phone = null;
            String website = null;
            String[] weekdayTexts = null;

            try {
                Map<String, Object> detailResponse = restTemplate.getForObject(detailUrl, Map.class);
                if (detailResponse != null && "OK".equals(detailResponse.get("status"))) {
                    Map<String, Object> result = (Map<String, Object>) detailResponse.get("result");
                    if (result != null) {
                        phone = (String) result.get("international_phone_number");
                        if (phone == null) phone = (String) result.get("formatted_phone_number");
                        website = (String) result.get("website");

                        Map<String, Object> detailHours = (Map<String, Object>) result.get("opening_hours");
                        if (detailHours != null) {
                            List<String> weekdayTextList = (List<String>) detailHours.get("weekday_text");
                            if (weekdayTextList != null) {
                                weekdayTexts = weekdayTextList.toArray(new String[0]);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.debug("Could not fetch place details for {}: {}", placeId, e.getMessage());
            }

            return NearbyMechanicDto.builder()
                    .placeId(placeId)
                    .name(name)
                    .address(vicinity)
                    .latitude(placeLat)
                    .longitude(placeLng)
                    .rating(rating)
                    .totalRatings(totalRatings)
                    .openNow(openNow)
                    .phone(phone)
                    .photoUrl(photoUrl)
                    .photoRef(photoRef)
                    .weekdayTexts(weekdayTexts)
                    .distance(distance)
                    .distanceMeters(distanceMeters)
                    .website(website)
                    .directionsUrl(directionsUrl)
                    .build();

        } catch (Exception e) {
            log.warn("Failed to enrich place: {}", e.getMessage());
            return null;
        }
    }

    // =========================================================================
    // DEMO / MOCK DATA (when no API key is configured)
    // =========================================================================

    private List<NearbyMechanicDto> getDemoNearbyMechanics(double userLat, double userLng) {
        List<NearbyMechanicDto> demos = new ArrayList<>();

        String[] weekdays = {"Monday: 9:00 AM – 7:00 PM", "Tuesday: 9:00 AM – 7:00 PM",
                "Wednesday: 9:00 AM – 7:00 PM", "Thursday: 9:00 AM – 7:00 PM",
                "Friday: 9:00 AM – 7:00 PM", "Saturday: 10:00 AM – 5:00 PM",
                "Sunday: Closed"};

        // Demo mechanic data: {latOffset, lngOffset, rating, totalRatings, name, address, openNow, phone}
        Object[][] demoData = {
                {0.008, 0.006, 4.8, 120, "Fast Track Auto Service", "123 Main St, near petrol pump", true, "+91-9876543210"},
                {-0.005, 0.010, 4.5, 85, "Precision Car Care", "45 Park Avenue, Sector 12", true, "+91-9876543211"},
                {0.012, -0.008, 4.2, 200, "City Garage & Workshop", "78 MG Road, Industrial Area", false, "+91-9876543212"},
                {-0.010, -0.005, 4.9, 50, "Elite Auto Solutions", "22 Lake View Road", true, "+91-9876543213"},
                {0.003, -0.012, 4.0, 300, "Budget Mechanic Shop", "55 Old Market Street", true, "+91-9876543214"},
                {0.015, 0.015, 4.6, 150, "ProTech Automotive", "90 Ring Road, near mall", false, "+91-9876543215"},
                {-0.007, 0.005, 4.7, 95, "Green Garage Services", "33 Garden Colony", true, "+91-9876543216"},
                {0.009, -0.003, 4.3, 180, "Sharma Auto Works", "12 Industrial Zone", true, "+91-9876543217"},
        };

        for (int i = 0; i < demoData.length; i++) {
            Object[] row = demoData[i];
            double latOffset = (Double) row[0];
            double lngOffset = (Double) row[1];
            double rating = (Double) row[2];
            int totalRatings = (Integer) row[3];
            String name = (String) row[4];
            String address = (String) row[5];
            boolean openNow = (Boolean) row[6];
            String phone = (String) row[7];

            double lat = userLat + latOffset;
            double lng = userLng + lngOffset;
            double dist = haversineDistance(userLat, userLng, lat, lng);

            demos.add(NearbyMechanicDto.builder()
                    .placeId("demo_place_" + i)
                    .name(name)
                    .address(address)
                    .latitude(lat)
                    .longitude(lng)
                    .rating(rating)
                    .totalRatings(totalRatings)
                    .openNow(openNow)
                    .phone(phone)
                    .distance(formatDistance(dist))
                    .distanceMeters(dist)
                    .weekdayTexts(weekdays)
                    .photoUrl(null)
                    .directionsUrl(String.format(
                            "https://www.google.com/maps/dir/?api=1&origin=%f,%f&destination=%f,%f&travelmode=driving",
                            userLat, userLng, lat, lng))
                    .build());
        }

        return demos;
    }

    // =========================================================================
    // HAVERSINE DISTANCE CALCULATION
    // =========================================================================

    public static double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_METERS * c;
    }

    public static String formatDistance(double meters) {
        if (meters < 1000) {
            return String.format("%.0f m", meters);
        } else {
            return String.format("%.1f km", meters / 1000);
        }
    }
}
