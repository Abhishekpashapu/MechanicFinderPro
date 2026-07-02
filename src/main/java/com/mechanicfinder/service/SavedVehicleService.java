package com.mechanicfinder.service;

import com.mechanicfinder.dto.SavedVehicleDto;
import com.mechanicfinder.entity.SavedVehicle;
import com.mechanicfinder.entity.User;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.SavedVehicleRepository;
import com.mechanicfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SavedVehicleService {

    private final SavedVehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public List<SavedVehicleDto> getUserVehicles(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return vehicleRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public SavedVehicleDto addVehicle(String email, SavedVehicleDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (dto.getIsPrimary() != null && dto.getIsPrimary()) {
            clearPrimaryFlag(user);
        }

        SavedVehicle vehicle = SavedVehicle.builder()
                .user(user)
                .vehicleType(dto.getVehicleType().toUpperCase())
                .companyName(dto.getCompanyName())
                .modelName(dto.getModelName())
                .variantName(dto.getVariantName())
                .registrationNumber(dto.getRegistrationNumber())
                .isPrimary(dto.getIsPrimary() != null && dto.getIsPrimary())
                .build();

        SavedVehicle saved = vehicleRepository.save(vehicle);
        log.info("Vehicle added for user {}: {} {} {}", email, dto.getCompanyName(), dto.getModelName(), dto.getVariantName());
        return toDto(saved);
    }

    @Transactional
    public SavedVehicleDto updateVehicle(String email, Long vehicleId, SavedVehicleDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        SavedVehicle vehicle = vehicleRepository.findByIdAndUser(vehicleId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        if (dto.getVehicleType() != null) vehicle.setVehicleType(dto.getVehicleType().toUpperCase());
        if (dto.getCompanyName() != null) vehicle.setCompanyName(dto.getCompanyName());
        if (dto.getModelName() != null) vehicle.setModelName(dto.getModelName());
        if (dto.getVariantName() != null) vehicle.setVariantName(dto.getVariantName());
        if (dto.getRegistrationNumber() != null) vehicle.setRegistrationNumber(dto.getRegistrationNumber());

        if (dto.getIsPrimary() != null) {
            if (dto.getIsPrimary()) clearPrimaryFlag(user);
            vehicle.setIsPrimary(dto.getIsPrimary());
        }

        SavedVehicle saved = vehicleRepository.save(vehicle);
        log.info("Vehicle {} updated for user {}", vehicleId, email);
        return toDto(saved);
    }

    @Transactional
    public void deleteVehicle(String email, Long vehicleId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        SavedVehicle vehicle = vehicleRepository.findByIdAndUser(vehicleId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        vehicleRepository.delete(vehicle);
        log.info("Vehicle {} deleted for user {}", vehicleId, email);
    }

    @Transactional
    public void setPrimaryVehicle(String email, Long vehicleId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        SavedVehicle vehicle = vehicleRepository.findByIdAndUser(vehicleId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));

        clearPrimaryFlag(user);
        vehicle.setIsPrimary(true);
        vehicleRepository.save(vehicle);
        log.info("Vehicle {} set as primary for user {}", vehicleId, email);
    }

    private void clearPrimaryFlag(User user) {
        List<SavedVehicle> vehicles = vehicleRepository.findByUserOrderByCreatedAtDesc(user);
        vehicles.forEach(v -> v.setIsPrimary(false));
        vehicleRepository.saveAll(vehicles);
    }

    private SavedVehicleDto toDto(SavedVehicle v) {
        return SavedVehicleDto.builder()
                .id(v.getId())
                .userId(v.getUser().getId())
                .vehicleType(v.getVehicleType())
                .companyName(v.getCompanyName())
                .modelName(v.getModelName())
                .variantName(v.getVariantName())
                .registrationNumber(v.getRegistrationNumber())
                .isPrimary(v.getIsPrimary())
                .createdAt(v.getCreatedAt() != null ? v.getCreatedAt().toString() : null)
                .build();
    }
}
