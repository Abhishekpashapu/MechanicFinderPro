package com.mechanicfinder.repository;

import com.mechanicfinder.entity.FavoriteMechanic;
import com.mechanicfinder.entity.Mechanic;
import com.mechanicfinder.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteMechanicRepository extends JpaRepository<FavoriteMechanic, Long> {
    List<FavoriteMechanic> findByUserOrderByCreatedAtDesc(User user);
    Optional<FavoriteMechanic> findByUserAndMechanic(User user, Mechanic mechanic);
    boolean existsByUserAndMechanic(User user, Mechanic mechanic);
    long countByUser(User user);
    void deleteByUserAndMechanic(User user, Mechanic mechanic);
}
