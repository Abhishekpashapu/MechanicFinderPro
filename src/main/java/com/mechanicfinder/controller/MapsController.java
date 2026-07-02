package com.mechanicfinder.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller that provides Google Maps configuration (API key) to the frontend.
 * The frontend uses this key to load the Google Maps JavaScript API.
 */
@RestController
@RequestMapping("/api/maps")
@RequiredArgsConstructor
public class MapsController {

    @Value("${google.maps.api.key}")
    private String googleMapsApiKey;

    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getMapsConfig() {
        // Never expose the real API key in production — use referrer restriction
        String apiKey = googleMapsApiKey;
        if (apiKey == null || apiKey.isEmpty() || apiKey.contains("DemoKey")) {
            apiKey = "";
        }
        return ResponseEntity.ok(Map.of("apiKey", apiKey));
    }
}
