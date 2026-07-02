package com.mechanicfinder.repository;

import com.mechanicfinder.entity.MechanicAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MechanicAvailabilityRepository extends JpaRepository<MechanicAvailability, Long> {
    List<MechanicAvailability> findByMechanicIdOrderByDayOfWeekAsc(Long mechanicId);
}
