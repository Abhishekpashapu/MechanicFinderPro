package com.mechanicfinder.repository;

import com.mechanicfinder.entity.SavedVehicle;
import com.mechanicfinder.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedVehicleRepository extends JpaRepository<SavedVehicle, Long> {
    List<SavedVehicle> findByUserOrderByCreatedAtDesc(User user);
    Optional<SavedVehicle> findByIdAndUser(Long id, User user);
    long countByUser(User user);
    void deleteByIdAndUser(Long id, User user);
}
