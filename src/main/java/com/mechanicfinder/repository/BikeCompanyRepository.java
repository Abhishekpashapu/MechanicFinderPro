package com.mechanicfinder.repository;

import com.mechanicfinder.entity.bike.BikeCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BikeCompanyRepository extends JpaRepository<BikeCompany, Long> {

    List<BikeCompany> findByIsActiveTrueOrderByNameAsc();

    Optional<BikeCompany> findBySlug(String slug);

    boolean existsByName(String name);
}
