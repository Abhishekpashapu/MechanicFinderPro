package com.mechanicfinder.repository;

import com.mechanicfinder.entity.car.CarCommonProblem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarCommonProblemRepository extends JpaRepository<CarCommonProblem, Long> {

    List<CarCommonProblem> findByVariantIdAndIsActiveTrue(Long variantId);

    List<CarCommonProblem> findByVariantId(Long variantId);
}
