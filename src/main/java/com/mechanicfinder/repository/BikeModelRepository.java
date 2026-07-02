package com.mechanicfinder.repository;

import com.mechanicfinder.entity.bike.BikeModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BikeModelRepository extends JpaRepository<BikeModel, Long> {

    List<BikeModel> findByCompanyIdAndIsActiveTrueOrderByNameAsc(Long companyId);

    List<BikeModel> findByCompanyId(Long companyId);

    boolean existsByCompanyIdAndName(Long companyId, String name);
}
