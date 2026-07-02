package com.mechanicfinder.service;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.entity.bike.*;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BikeService {

    private final BikeCompanyRepository companyRepo;
    private final BikeModelRepository modelRepo;
    private final BikeVariantRepository variantRepo;
    private final BikeCommonProblemRepository problemRepo;

    // =====================================================================
    // PUBLIC WIZARD ENDPOINTS
    // =====================================================================

    public List<BikeCompanyDto> getAllActiveCompanies() {
        return companyRepo.findByIsActiveTrueOrderByNameAsc().stream()
                .map(c -> BikeCompanyDto.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .slug(c.getSlug())
                        .logoUrl(c.getLogoUrl())
                        .isActive(c.getIsActive())
                        .modelCount(modelRepo.findByCompanyIdAndIsActiveTrueOrderByNameAsc(c.getId()).size())
                        .build())
                .collect(Collectors.toList());
    }

    public List<BikeModelDto> getModelsByCompany(Long companyId) {
        if (!companyRepo.existsById(companyId)) {
            throw new ResourceNotFoundException("Bike company not found with id: " + companyId);
        }
        return modelRepo.findByCompanyIdAndIsActiveTrueOrderByNameAsc(companyId).stream()
                .map(m -> BikeModelDto.builder()
                        .id(m.getId())
                        .companyId(m.getCompanyId())
                        .companyName(m.getCompany().getName())
                        .name(m.getName())
                        .slug(m.getSlug())
                        .isActive(m.getIsActive())
                        .variantCount(variantRepo.findByModelIdAndIsActiveTrue(m.getId()).size())
                        .build())
                .collect(Collectors.toList());
    }

    public List<String> getFuelTypesByModel(Long modelId) {
        if (!modelRepo.existsById(modelId)) {
            throw new ResourceNotFoundException("Bike model not found with id: " + modelId);
        }
        return variantRepo.findDistinctFuelTypesByModelId(modelId);
    }

    public List<Integer> getYearsByModelAndFuelType(Long modelId, String fuelType) {
        if (!modelRepo.existsById(modelId)) {
            throw new ResourceNotFoundException("Bike model not found with id: " + modelId);
        }
        return variantRepo.findDistinctYearsByModelIdAndFuelType(modelId, fuelType);
    }

    public BikeVariantDto resolveVariant(Long modelId, String fuelType, Integer year) {
        BikeVariant variant = variantRepo.findByModelIdAndFuelTypeAndYear(modelId, fuelType, year)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No variant found for model " + modelId + ", fuel " + fuelType + ", year " + year));

        return BikeVariantDto.builder()
                .id(variant.getId())
                .modelId(variant.getModelId())
                .modelName(variant.getModel().getName())
                .companyName(variant.getModel().getCompany().getName())
                .fuelType(variant.getFuelType())
                .year(variant.getYear())
                .isActive(variant.getIsActive())
                .build();
    }

    public List<BikeCommonProblemDto> getProblemsByVariant(Long variantId) {
        if (!variantRepo.existsById(variantId)) {
            throw new ResourceNotFoundException("Bike variant not found with id: " + variantId);
        }
        return problemRepo.findByVariantIdAndIsActiveTrue(variantId).stream()
                .map(p -> BikeCommonProblemDto.builder()
                        .id(p.getId())
                        .variantId(p.getVariantId())
                        .problemName(p.getProblemName())
                        .description(p.getDescription())
                        .severity(p.getSeverity())
                        .estimatedCost(p.getEstimatedCost())
                        .isActive(p.getIsActive())
                        .build())
                .collect(Collectors.toList());
    }

    // =====================================================================
    // ADMIN CRUD - Companies
    // =====================================================================

    public List<BikeCompanyDto> getAllCompanies() {
        return companyRepo.findAll().stream()
                .map(c -> BikeCompanyDto.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .slug(c.getSlug())
                        .logoUrl(c.getLogoUrl())
                        .isActive(c.getIsActive())
                        .modelCount(modelRepo.findByCompanyId(c.getId()).size())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public BikeCompanyDto createCompany(BikeCompanyDto dto) {
        if (companyRepo.existsByName(dto.getName())) {
            throw new BadRequestException("Company already exists with name: " + dto.getName());
        }
        String slug = dto.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        BikeCompany company = BikeCompany.builder()
                .name(dto.getName())
                .slug(slug)
                .logoUrl(dto.getLogoUrl())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();
        company = companyRepo.save(company);
        return BikeCompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .slug(company.getSlug())
                .logoUrl(company.getLogoUrl())
                .isActive(company.getIsActive())
                .modelCount(0)
                .build();
    }

    @Transactional
    public BikeCompanyDto updateCompany(Long id, BikeCompanyDto dto) {
        BikeCompany company = companyRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        company.setName(dto.getName());
        company.setSlug(dto.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", ""));
        company.setLogoUrl(dto.getLogoUrl());
        company.setIsActive(dto.getIsActive());
        company = companyRepo.save(company);
        return BikeCompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .slug(company.getSlug())
                .logoUrl(company.getLogoUrl())
                .isActive(company.getIsActive())
                .build();
    }

    @Transactional
    public void deleteCompany(Long id) {
        BikeCompany company = companyRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
        company.setIsActive(false);
        companyRepo.save(company);
    }

    // =====================================================================
    // ADMIN CRUD - Models
    // =====================================================================

    public List<BikeModelDto> getAllModels() {
        return modelRepo.findAll().stream()
                .map(m -> BikeModelDto.builder()
                        .id(m.getId())
                        .companyId(m.getCompanyId())
                        .companyName(m.getCompany().getName())
                        .name(m.getName())
                        .slug(m.getSlug())
                        .isActive(m.getIsActive())
                        .variantCount(variantRepo.findByModelIdAndIsActiveTrue(m.getId()).size())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public BikeModelDto createModel(BikeModelDto dto) {
        BikeCompany company = companyRepo.findById(dto.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + dto.getCompanyId()));

        if (modelRepo.existsByCompanyIdAndName(dto.getCompanyId(), dto.getName())) {
            throw new BadRequestException("Model already exists: " + dto.getName() + " for company " + company.getName());
        }

        String slug = dto.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        BikeModel model = BikeModel.builder()
                .company(company)
                .name(dto.getName())
                .slug(slug)
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();
        model = modelRepo.save(model);
        return BikeModelDto.builder()
                .id(model.getId())
                .companyId(model.getCompanyId())
                .companyName(company.getName())
                .name(model.getName())
                .slug(model.getSlug())
                .isActive(model.getIsActive())
                .variantCount(0)
                .build();
    }

    @Transactional
    public BikeModelDto updateModel(Long id, BikeModelDto dto) {
        BikeModel model = modelRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));

        if (dto.getCompanyId() != null) {
            BikeCompany company = companyRepo.findById(dto.getCompanyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + dto.getCompanyId()));
            model.setCompany(company);
        }
        model.setName(dto.getName());
        model.setSlug(dto.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", ""));
        model.setIsActive(dto.getIsActive());
        model = modelRepo.save(model);
        return BikeModelDto.builder()
                .id(model.getId())
                .companyId(model.getCompanyId())
                .companyName(model.getCompany().getName())
                .name(model.getName())
                .slug(model.getSlug())
                .isActive(model.getIsActive())
                .build();
    }

    @Transactional
    public void deleteModel(Long id) {
        BikeModel model = modelRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + id));
        model.setIsActive(false);
        modelRepo.save(model);
    }

    // =====================================================================
    // ADMIN CRUD - Variants
    // =====================================================================

    public List<BikeVariantDto> getAllVariants() {
        return variantRepo.findAll().stream()
                .map(v -> BikeVariantDto.builder()
                        .id(v.getId())
                        .modelId(v.getModelId())
                        .modelName(v.getModel().getName())
                        .companyName(v.getModel().getCompany().getName())
                        .fuelType(v.getFuelType())
                        .year(v.getYear())
                        .isActive(v.getIsActive())
                        .build())
                .collect(Collectors.toList());
    }

    public List<BikeVariantDto> getVariantsByModel(Long modelId) {
        return variantRepo.findByModelIdAndIsActiveTrue(modelId).stream()
                .map(v -> BikeVariantDto.builder()
                        .id(v.getId())
                        .modelId(v.getModelId())
                        .modelName(v.getModel().getName())
                        .companyName(v.getModel().getCompany().getName())
                        .fuelType(v.getFuelType())
                        .year(v.getYear())
                        .isActive(v.getIsActive())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public BikeVariantDto createVariant(BikeVariantDto dto) {
        BikeModel model = modelRepo.findById(dto.getModelId())
                .orElseThrow(() -> new ResourceNotFoundException("Model not found with id: " + dto.getModelId()));

        if (variantRepo.existsByModelIdAndFuelTypeAndYear(dto.getModelId(), dto.getFuelType(), dto.getYear())) {
            throw new BadRequestException("Variant already exists for model " + model.getName()
                    + ", fuel " + dto.getFuelType() + ", year " + dto.getYear());
        }

        BikeVariant variant = BikeVariant.builder()
                .model(model)
                .fuelType(dto.getFuelType())
                .year(dto.getYear())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();
        variant = variantRepo.save(variant);
        return BikeVariantDto.builder()
                .id(variant.getId())
                .modelId(variant.getModelId())
                .modelName(model.getName())
                .companyName(model.getCompany().getName())
                .fuelType(variant.getFuelType())
                .year(variant.getYear())
                .isActive(variant.getIsActive())
                .build();
    }

    @Transactional
    public void deleteVariant(Long id) {
        BikeVariant variant = variantRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found with id: " + id));
        variant.setIsActive(false);
        variantRepo.save(variant);
    }

    // =====================================================================
    // ADMIN CRUD - Common Problems
    // =====================================================================

    public List<BikeCommonProblemDto> getAllProblems() {
        return problemRepo.findAll().stream()
                .map(p -> BikeCommonProblemDto.builder()
                        .id(p.getId())
                        .variantId(p.getVariantId())
                        .problemName(p.getProblemName())
                        .description(p.getDescription())
                        .severity(p.getSeverity())
                        .estimatedCost(p.getEstimatedCost())
                        .isActive(p.getIsActive())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional
    public BikeCommonProblemDto createProblem(BikeCommonProblemDto dto) {
        variantRepo.findById(dto.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found with id: " + dto.getVariantId()));

        BikeCommonProblem problem = BikeCommonProblem.builder()
                .variantId(dto.getVariantId())
                .problemName(dto.getProblemName())
                .description(dto.getDescription())
                .severity(dto.getSeverity() != null ? dto.getSeverity() : "medium")
                .estimatedCost(dto.getEstimatedCost())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();
        problem = problemRepo.save(problem);
        return BikeCommonProblemDto.builder()
                .id(problem.getId())
                .variantId(problem.getVariantId())
                .problemName(problem.getProblemName())
                .description(problem.getDescription())
                .severity(problem.getSeverity())
                .estimatedCost(problem.getEstimatedCost())
                .isActive(problem.getIsActive())
                .build();
    }

    @Transactional
    public BikeCommonProblemDto updateProblem(Long id, BikeCommonProblemDto dto) {
        BikeCommonProblem problem = problemRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + id));

        if (dto.getVariantId() != null) {
            variantRepo.findById(dto.getVariantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Variant not found with id: " + dto.getVariantId()));
            problem.setVariantId(dto.getVariantId());
        }
        problem.setProblemName(dto.getProblemName());
        problem.setDescription(dto.getDescription());
        problem.setSeverity(dto.getSeverity());
        problem.setEstimatedCost(dto.getEstimatedCost());
        problem.setIsActive(dto.getIsActive());
        problem = problemRepo.save(problem);
        return BikeCommonProblemDto.builder()
                .id(problem.getId())
                .variantId(problem.getVariantId())
                .problemName(problem.getProblemName())
                .description(problem.getDescription())
                .severity(problem.getSeverity())
                .estimatedCost(problem.getEstimatedCost())
                .isActive(problem.getIsActive())
                .build();
    }

    @Transactional
    public void deleteProblem(Long id) {
        BikeCommonProblem problem = problemRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found with id: " + id));
        problem.setIsActive(false);
        problemRepo.save(problem);
    }
}
