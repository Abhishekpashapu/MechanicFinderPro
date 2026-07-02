package com.mechanicfinder.repository;

import com.mechanicfinder.entity.bike.BikeCommonProblem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BikeCommonProblemRepository extends JpaRepository<BikeCommonProblem, Long> {

    List<BikeCommonProblem> findByVariantIdAndIsActiveTrue(Long variantId);

    List<BikeCommonProblem> findByVariantId(Long variantId);
}
