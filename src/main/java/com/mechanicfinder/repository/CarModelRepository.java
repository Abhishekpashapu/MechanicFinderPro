package com.mechanicfinder.repository;

import com.mechanicfinder.entity.car.CarModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarModelRepository extends JpaRepository<CarModel, Long> {

    List<CarModel> findByCompanyIdAndIsActiveTrueOrderByNameAsc(Long companyId);

    List<CarModel> findByCompanyId(Long companyId);

    boolean existsByCompanyIdAndName(Long companyId, String name);
}
