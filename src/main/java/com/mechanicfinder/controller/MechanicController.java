package com.mechanicfinder.controller;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.service.GoogleMapsService;
import com.mechanicfinder.service.MechanicService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mechanics")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Mechanics", description = "Mechanic management endpoints")
public class MechanicController {

    private final MechanicService mechanicService;
    private final GoogleMapsService googleMapsService;

    @GetMapping
    @Operation(summary = "Get all mechanics", description = "Returns paginated list of active mechanics")
    public ResponseEntity<Page<MechanicDto>> getAllMechanics(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(mechanicService.getAllMechanics(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get mechanic by ID", description = "Returns a specific mechanic's details")
    public ResponseEntity<MechanicDto> getMechanicById(@PathVariable Long id) {
        return ResponseEntity.ok(mechanicService.getMechanicById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search mechanics", description = "Search mechanics by specialty, city, state, and vehicle type")
    public ResponseEntity<Page<MechanicDto>> searchMechanics(
            @RequestParam(required = false) String specialty,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String vehicleType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(mechanicService.searchMechanics(specialty, city, state, vehicleType, page, size));
    }

    @GetMapping("/top-rated")
    @Operation(summary = "Get top rated mechanics", description = "Returns top rated mechanics")
    public ResponseEntity<List<MechanicDto>> getTopRated(
            @RequestParam(defaultValue = "6") int limit) {
        return ResponseEntity.ok(mechanicService.getTopRatedMechanics(limit));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Find nearby mechanics", description = "Find mechanics near a GPS location using Google Places API")
    public ResponseEntity<List<NearbyMechanicDto>> findNearbyMechanics(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5000") int radius) {
        log.info("Finding nearby mechanics near lat={}, lng={}, radius={}m", lat, lng, radius);
        List<NearbyMechanicDto> mechanics = googleMapsService.findNearbyMechanics(lat, lng, radius);
        return ResponseEntity.ok(mechanics);
    }

    @GetMapping("/{id}/details")
    @Operation(summary = "Get mechanic full details", description = "Returns comprehensive mechanic details including services, availability, reviews")
    public ResponseEntity<MechanicDetailDto> getMechanicDetails(
            @PathVariable Long id,
            @RequestParam(required = false) Double userLat,
            @RequestParam(required = false) Double userLng) {
        return ResponseEntity.ok(mechanicService.getMechanicDetails(id, userLat, userLng));
    }

    @GetMapping("/{id}/services")
    @Operation(summary = "Get mechanic services", description = "Returns services offered by a mechanic with prices")
    public ResponseEntity<List<MechanicServiceItemDto>> getMechanicServices(@PathVariable Long id) {
        MechanicDetailDto details = mechanicService.getMechanicDetails(id, null, null);
        return ResponseEntity.ok(details.getServices());
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "Get mechanic availability", description = "Returns weekly availability schedule")
    public ResponseEntity<List<MechanicAvailabilityDto>> getMechanicAvailability(@PathVariable Long id) {
        MechanicDetailDto details = mechanicService.getMechanicDetails(id, null, null);
        return ResponseEntity.ok(details.getAvailability());
    }

    @GetMapping("/specialty/{specialty}")
    @Operation(summary = "Find by specialty", description = "Find mechanics by specialty")
    public ResponseEntity<List<MechanicDto>> findBySpecialty(@PathVariable String specialty) {
        return ResponseEntity.ok(mechanicService.findBySpecialty(specialty));
    }

    @GetMapping("/city/{city}")
    @Operation(summary = "Find by city", description = "Find mechanics by city")
    public ResponseEntity<List<MechanicDto>> findByCity(@PathVariable String city) {
        return ResponseEntity.ok(mechanicService.findByCity(city));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create mechanic", description = "Add a new mechanic (Admin only)")
    public ResponseEntity<MechanicDto> createMechanic(@Valid @RequestBody MechanicDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mechanicService.createMechanic(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update mechanic", description = "Update a mechanic's details (Admin only)")
    public ResponseEntity<MechanicDto> updateMechanic(@PathVariable Long id,
                                                       @Valid @RequestBody MechanicDto dto) {
        return ResponseEntity.ok(mechanicService.updateMechanic(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete mechanic", description = "Soft-delete a mechanic (Admin only)")
    public ResponseEntity<Void> deleteMechanic(@PathVariable Long id) {
        mechanicService.deleteMechanic(id);
        return ResponseEntity.noContent().build();
    }
}
