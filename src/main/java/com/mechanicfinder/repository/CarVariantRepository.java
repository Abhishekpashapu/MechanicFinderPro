package com.mechanicfinder.repository;

import com.mechanicfinder.entity.car.CarVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarVariantRepository extends JpaRepository<CarVariant, Long> {

    List<CarVariant> findByModelIdAndIsActiveTrue(Long modelId);

    @Query("SELECT DISTINCT v.fuelType FROM CarVariant v WHERE v.modelId = :modelId AND v.isActive = true ORDER BY v.fuelType")
    List<String> findDistinctFuelTypesByModelId(@Param("modelId") Long modelId);

    @Query("SELECT DISTINCT v.year FROM CarVariant v WHERE v.modelId = :modelId AND v.fuelType = :fuelType AND v.isActive = true ORDER BY v.year DESC")
    List<Integer> findDistinctYearsByModelIdAndFuelType(@Param("modelId") Long modelId, @Param("fuelType") String fuelType);

    Optional<CarVariant> findByModelIdAndFuelTypeAndYear(Long modelId, String fuelType, Integer year);

    boolean existsByModelIdAndFuelTypeAndYear(Long modelId, String fuelType, Integer year);
}
