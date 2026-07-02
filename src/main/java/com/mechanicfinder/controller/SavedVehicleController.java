package com.mechanicfinder.controller;

import com.mechanicfinder.dto.SavedVehicleDto;
import com.mechanicfinder.service.SavedVehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/profile/vehicles")
@RequiredArgsConstructor
@Tag(name = "Saved Vehicles", description = "Manage user's saved vehicles")
public class SavedVehicleController {

    private final SavedVehicleService vehicleService;

    @GetMapping
    @Operation(summary = "Get user's vehicles")
    public ResponseEntity<List<SavedVehicleDto>> getVehicles(Principal principal) {
        return ResponseEntity.ok(vehicleService.getUserVehicles(principal.getName()));
    }

    @PostMapping
    @Operation(summary = "Add a vehicle")
    public ResponseEntity<SavedVehicleDto> addVehicle(
            Principal principal,
            @Valid @RequestBody SavedVehicleDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vehicleService.addVehicle(principal.getName(), dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a vehicle")
    public ResponseEntity<SavedVehicleDto> updateVehicle(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody SavedVehicleDto dto) {
        return ResponseEntity.ok(vehicleService.updateVehicle(principal.getName(), id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a vehicle")
    public ResponseEntity<Void> deleteVehicle(Principal principal, @PathVariable Long id) {
        vehicleService.deleteVehicle(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/primary")
    @Operation(summary = "Set vehicle as primary")
    public ResponseEntity<Void> setPrimary(Principal principal, @PathVariable Long id) {
        vehicleService.setPrimaryVehicle(principal.getName(), id);
        return ResponseEntity.ok().build();
    }
}
