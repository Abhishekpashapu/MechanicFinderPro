package com.mechanicfinder.controller;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.service.BikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bike")
@RequiredArgsConstructor
public class BikeController {

    private final BikeService bikeService;

    /**
     * Step 1: Get all active bike companies.
     */
    @GetMapping("/companies")
    public ResponseEntity<List<BikeCompanyDto>> getAllCompanies() {
        return ResponseEntity.ok(bikeService.getAllActiveCompanies());
    }

    /**
     * Step 2: Get models for a selected company.
     */
    @GetMapping("/companies/{companyId}/models")
    public ResponseEntity<List<BikeModelDto>> getModelsByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(bikeService.getModelsByCompany(companyId));
    }

    /**
     * Step 3: Get available fuel types for a selected model.
     */
    @GetMapping("/models/{modelId}/fuel-types")
    public ResponseEntity<List<String>> getFuelTypesByModel(@PathVariable Long modelId) {
        return ResponseEntity.ok(bikeService.getFuelTypesByModel(modelId));
    }

    /**
     * Step 4: Get available years for a model + fuel type combination.
     */
    @GetMapping("/models/{modelId}/years")
    public ResponseEntity<List<Integer>> getYearsByModelAndFuelType(
            @PathVariable Long modelId,
            @RequestParam String fuelType) {
        return ResponseEntity.ok(bikeService.getYearsByModelAndFuelType(modelId, fuelType));
    }

    /**
     * Step 4b: Resolve the specific variant ID from model + fuel + year.
     */
    @GetMapping("/variants/resolve")
    public ResponseEntity<BikeVariantDto> resolveVariant(
            @RequestParam Long modelId,
            @RequestParam String fuelType,
            @RequestParam Integer year) {
        return ResponseEntity.ok(bikeService.resolveVariant(modelId, fuelType, year));
    }

    /**
     * Step 5: Get common problems for a selected variant.
     */
    @GetMapping("/variants/{variantId}/problems")
    public ResponseEntity<List<BikeCommonProblemDto>> getProblemsByVariant(@PathVariable Long variantId) {
        return ResponseEntity.ok(bikeService.getProblemsByVariant(variantId));
    }
}
