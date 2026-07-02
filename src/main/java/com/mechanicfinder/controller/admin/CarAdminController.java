package com.mechanicfinder.controller.admin;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.service.CarService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/car")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class CarAdminController {

    private final CarService carService;

    // =====================================================================
    // COMPANIES CRUD
    // =====================================================================

    @GetMapping("/companies")
    public ResponseEntity<List<CarCompanyDto>> getAllCompanies() {
        return ResponseEntity.ok(carService.getAllCompanies());
    }

    @PostMapping("/companies")
    public ResponseEntity<CarCompanyDto> createCompany(@RequestBody CarCompanyDto dto) {
        return ResponseEntity.ok(carService.createCompany(dto));
    }

    @PutMapping("/companies/{id}")
    public ResponseEntity<CarCompanyDto> updateCompany(@PathVariable Long id, @RequestBody CarCompanyDto dto) {
        return ResponseEntity.ok(carService.updateCompany(id, dto));
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
        carService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================================================
    // MODELS CRUD
    // =====================================================================

    @GetMapping("/models")
    public ResponseEntity<List<CarModelDto>> getAllModels() {
        return ResponseEntity.ok(carService.getAllModels());
    }

    @PostMapping("/models")
    public ResponseEntity<CarModelDto> createModel(@RequestBody CarModelDto dto) {
        return ResponseEntity.ok(carService.createModel(dto));
    }

    @PutMapping("/models/{id}")
    public ResponseEntity<CarModelDto> updateModel(@PathVariable Long id, @RequestBody CarModelDto dto) {
        return ResponseEntity.ok(carService.updateModel(id, dto));
    }

    @DeleteMapping("/models/{id}")
    public ResponseEntity<Void> deleteModel(@PathVariable Long id) {
        carService.deleteModel(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================================================
    // VARIANTS CRUD
    // =====================================================================

    @GetMapping("/variants")
    public ResponseEntity<List<CarVariantDto>> getAllVariants() {
        return ResponseEntity.ok(carService.getAllVariants());
    }

    @GetMapping("/models/{modelId}/variants")
    public ResponseEntity<List<CarVariantDto>> getVariantsByModel(@PathVariable Long modelId) {
        return ResponseEntity.ok(carService.getVariantsByModel(modelId));
    }

    @PostMapping("/variants")
    public ResponseEntity<CarVariantDto> createVariant(@RequestBody CarVariantDto dto) {
        return ResponseEntity.ok(carService.createVariant(dto));
    }

    @DeleteMapping("/variants/{id}")
    public ResponseEntity<Void> deleteVariant(@PathVariable Long id) {
        carService.deleteVariant(id);
        return ResponseEntity.noContent().build();
    }

    // =====================================================================
    // COMMON PROBLEMS CRUD
    // =====================================================================

    @GetMapping("/problems")
    public ResponseEntity<List<CarCommonProblemDto>> getAllProblems() {
        return ResponseEntity.ok(carService.getAllProblems());
    }

    @PostMapping("/problems")
    public ResponseEntity<CarCommonProblemDto> createProblem(@RequestBody CarCommonProblemDto dto) {
        return ResponseEntity.ok(carService.createProblem(dto));
    }

    @PutMapping("/problems/{id}")
    public ResponseEntity<CarCommonProblemDto> updateProblem(@PathVariable Long id, @RequestBody CarCommonProblemDto dto) {
        return ResponseEntity.ok(carService.updateProblem(id, dto));
    }

    @DeleteMapping("/problems/{id}")
    public ResponseEntity<Void> deleteProblem(@PathVariable Long id) {
        carService.deleteProblem(id);
        return ResponseEntity.noContent().build();
    }
}
