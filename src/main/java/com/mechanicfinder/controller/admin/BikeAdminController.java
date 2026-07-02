package com.mechanicfinder.controller.admin;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.service.BikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/bike")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class BikeAdminController {

    private final BikeService bikeService;

    // =====================================================================
    // COMPANIES CRUD
    // =====================================================================

    @GetMapping("/companies")
    public ResponseEntity<List<BikeCompanyDto>> getAllCompanies() {
        return ResponseEntity.ok(bikeService.getAllCompanies());
    }

    @PostMapping("/companies")
    public ResponseEntity<BikeCompanyDto> createCompany(@RequestBody BikeCompanyDto dto) {
        return ResponseEntity.ok(bikeService.createCompany(dto));
    }

    @PutMapping("/companies/{id}")
    public ResponseEntity<BikeCompanyDto> updateCompany(@PathVariable Long id, @RequestBody BikeCompanyDto dto) {
        return ResponseEntity.ok(bikeService.updateCompany(id, dto));
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
        bikeService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================================================
    // MODELS CRUD
    // =====================================================================

    @GetMapping("/models")
    public ResponseEntity<List<BikeModelDto>> getAllModels() {
        return ResponseEntity.ok(bikeService.getAllModels());
    }

    @PostMapping("/models")
    public ResponseEntity<BikeModelDto> createModel(@RequestBody BikeModelDto dto) {
        return ResponseEntity.ok(bikeService.createModel(dto));
    }

    @PutMapping("/models/{id}")
    public ResponseEntity<BikeModelDto> updateModel(@PathVariable Long id, @RequestBody BikeModelDto dto) {
        return ResponseEntity.ok(bikeService.updateModel(id, dto));
    }

    @DeleteMapping("/models/{id}")
    public ResponseEntity<Void> deleteModel(@PathVariable Long id) {
        bikeService.deleteModel(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================================================
    // VARIANTS CRUD
    // =====================================================================

    @GetMapping("/variants")
    public ResponseEntity<List<BikeVariantDto>> getAllVariants() {
        return ResponseEntity.ok(bikeService.getAllVariants());
    }

    @GetMapping("/models/{modelId}/variants")
    public ResponseEntity<List<BikeVariantDto>> getVariantsByModel(@PathVariable Long modelId) {
        return ResponseEntity.ok(bikeService.getVariantsByModel(modelId));
    }

    @PostMapping("/variants")
    public ResponseEntity<BikeVariantDto> createVariant(@RequestBody BikeVariantDto dto) {
        return ResponseEntity.ok(bikeService.createVariant(dto));
    }

    @DeleteMapping("/variants/{id}")
    public ResponseEntity<Void> deleteVariant(@PathVariable Long id) {
        bikeService.deleteVariant(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================================================
    // COMMON PROBLEMS CRUD
    // =====================================================================

    @GetMapping("/problems")
    public ResponseEntity<List<BikeCommonProblemDto>> getAllProblems() {
        return ResponseEntity.ok(bikeService.getAllProblems());
    }

    @PostMapping("/problems")
    public ResponseEntity<BikeCommonProblemDto> createProblem(@RequestBody BikeCommonProblemDto dto) {
        return ResponseEntity.ok(bikeService.createProblem(dto));
    }

    @PutMapping("/problems/{id}")
    public ResponseEntity<BikeCommonProblemDto> updateProblem(@PathVariable Long id, @RequestBody BikeCommonProblemDto dto) {
        return ResponseEntity.ok(bikeService.updateProblem(id, dto));
    }

    @DeleteMapping("/problems/{id}")
    public ResponseEntity<Void> deleteProblem(@PathVariable Long id) {
        bikeService.deleteProblem(id);
        return ResponseEntity.noContent().build();
    }
}
