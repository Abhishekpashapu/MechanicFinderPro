package com.mechanicfinder.repository;

import com.mechanicfinder.entity.Mechanic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MechanicRepository extends JpaRepository<Mechanic, Long> {

    Page<Mechanic> findByActiveTrue(Pageable pageable);

    List<Mechanic> findBySpecialtyContainingIgnoreCaseAndActiveTrue(String specialty);

    List<Mechanic> findByCityContainingIgnoreCaseAndActiveTrue(String city);

    List<Mechanic> findByStateContainingIgnoreCaseAndActiveTrue(String state);

    @Query("SELECT m FROM Mechanic m WHERE m.active = true AND " +
           "(:specialty IS NULL OR LOWER(m.specialty) LIKE LOWER(CONCAT('%', :specialty, '%'))) AND " +
           "(:city IS NULL OR LOWER(m.city) LIKE LOWER(CONCAT('%', :city, '%'))) AND " +
           "(:state IS NULL OR LOWER(m.state) LIKE LOWER(CONCAT('%', :state, '%'))) AND " +
           "(:vehicleType IS NULL OR m.vehicleType = :vehicleType OR m.vehicleType = 'BOTH')")
    Page<Mechanic> searchMechanics(@Param("specialty") String specialty,
                                   @Param("city") String city,
                                   @Param("state") String state,
                                   @Param("vehicleType") String vehicleType,
                                   Pageable pageable);

    @Query("SELECT m FROM Mechanic m WHERE m.active = true ORDER BY m.averageRating DESC")
    List<Mechanic> findTopRatedMechanics(Pageable pageable);

    boolean existsByEmail(String email);
}
