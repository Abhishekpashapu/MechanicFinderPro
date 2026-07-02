package com.mechanicfinder.repository;

import com.mechanicfinder.entity.car.CarCompany;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarCompanyRepository extends JpaRepository<CarCompany, Long> {

    List<CarCompany> findByIsActiveTrueOrderByNameAsc();

    Optional<CarCompany> findBySlug(String slug);

    boolean existsByName(String name);
}
