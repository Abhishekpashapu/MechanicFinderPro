package com.mechanicfinder.repository;

import com.mechanicfinder.entity.MechanicServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MechanicServiceItemRepository extends JpaRepository<MechanicServiceItem, Long> {
    List<MechanicServiceItem> findByMechanicIdAndActiveTrueOrderByCategoryAscServiceNameAsc(Long mechanicId);
    List<MechanicServiceItem> findByMechanicId(Long mechanicId);
}
