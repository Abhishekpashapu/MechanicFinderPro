package com.mechanicfinder.repository;

import com.mechanicfinder.entity.bike.BikeVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BikeVariantRepository extends JpaRepository<BikeVariant, Long> {

    List<BikeVariant> findByModelIdAndIsActiveTrue(Long modelId);

    @Query("SELECT DISTINCT v.fuelType FROM BikeVariant v WHERE v.modelId = :modelId AND v.isActive = true ORDER BY v.fuelType")
    List<String> findDistinctFuelTypesByModelId(@Param("modelId") Long modelId);

    @Query("SELECT DISTINCT v.year FROM BikeVariant v WHERE v.modelId = :modelId AND v.fuelType = :fuelType AND v.isActive = true ORDER BY v.year DESC")
    List<Integer> findDistinctYearsByModelIdAndFuelType(@Param("modelId") Long modelId, @Param("fuelType") String fuelType);

    Optional<BikeVariant> findByModelIdAndFuelTypeAndYear(Long modelId, String fuelType, Integer year);

    boolean existsByModelIdAndFuelTypeAndYear(Long modelId, String fuelType, Integer year);
}
