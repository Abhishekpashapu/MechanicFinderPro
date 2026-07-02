package com.mechanicfinder.repository;

import com.mechanicfinder.entity.RepairEstimate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairEstimateRepository extends JpaRepository<RepairEstimate, Long> {

    List<RepairEstimate> findByVehicleType(String vehicleType);

    List<RepairEstimate> findByVehicleTypeAndProblemCategory(
            String vehicleType, String problemCategory);

    /** Full-text style search using LIKE on keywords and problem description */
    @Query("SELECT r FROM RepairEstimate r WHERE r.vehicleType = :vehicleType AND " +
           "(LOWER(r.problemDescription) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.keywords) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(r.problemCategory) LIKE LOWER(CONCAT('%', :query, '%'))) " +
           "ORDER BY r.commonRating DESC")
    List<RepairEstimate> searchByVehicleTypeAndQuery(
            @Param("vehicleType") String vehicleType,
            @Param("query") String query);

    /** Find by problem category ordered by popularity */
    List<RepairEstimate> findByVehicleTypeAndProblemCategoryOrderByCommonRatingDesc(
            String vehicleType, String problemCategory);

    /** Get distinct problem categories for a vehicle type */
    @Query("SELECT DISTINCT r.problemCategory FROM RepairEstimate r WHERE r.vehicleType = :vehicleType ORDER BY r.problemCategory")
    List<String> findDistinctCategoriesByVehicleType(@Param("vehicleType") String vehicleType);
}
