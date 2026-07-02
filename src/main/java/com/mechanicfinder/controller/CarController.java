package com.mechanicfinder.controller;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/car")
@RequiredArgsConstructor
public class CarController {

    private final CarService carService;

    /**
     * Step 1: Get all active car companies.
     */
    @GetMapping("/companies")
    public ResponseEntity<List<CarCompanyDto>> getAllCompanies() {
        return ResponseEntity.ok(carService.getAllActiveCompanies());
    }

    /**
     * Step 2: Get models for a selected company.
     */
    @GetMapping("/companies/{companyId}/models")
    public ResponseEntity<List<CarModelDto>> getModelsByCompany(@PathVariable Long companyId) {
        return ResponseEntity.ok(carService.getModelsByCompany(companyId));
    }

    /**
     * Step 3: Get available fuel types for a selected model.
     */
    @GetMapping("/models/{modelId}/fuel-types")
    public ResponseEntity<List<String>> getFuelTypesByModel(@PathVariable Long modelId) {
        return ResponseEntity.ok(carService.getFuelTypesByModel(modelId));
    }

    /**
     * Step 4: Get available years for a model + fuel type combination.
     */
    @GetMapping("/models/{modelId}/years")
    public ResponseEntity<List<Integer>> getYearsByModelAndFuelType(
            @PathVariable Long modelId,
            @RequestParam String fuelType) {
        return ResponseEntity.ok(carService.getYearsByModelAndFuelType(modelId, fuelType));
    }

    /**
     * Step 4b: Resolve the specific variant ID from model + fuel + year.
     */
    @GetMapping("/variants/resolve")
    public ResponseEntity<CarVariantDto> resolveVariant(
            @RequestParam Long modelId,
            @RequestParam String fuelType,
            @RequestParam Integer year) {
        return ResponseEntity.ok(carService.resolveVariant(modelId, fuelType, year));
    }

    /**
     * Step 5: Get common problems for a selected variant.
     */
    @GetMapping("/variants/{variantId}/problems")
    public ResponseEntity<List<CarCommonProblemDto>> getProblemsByVariant(@PathVariable Long variantId) {
        return ResponseEntity.ok(carService.getProblemsByVariant(variantId));
    }
}
