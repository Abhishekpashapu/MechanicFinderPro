package com.mechanicfinder.repository;

import com.mechanicfinder.entity.Mechanic;
import com.mechanicfinder.entity.Review;
import com.mechanicfinder.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByMechanicOrderByCreatedAtDesc(Mechanic mechanic, Pageable pageable);

    Optional<Review> findByUserAndMechanic(User user, Mechanic mechanic);

    boolean existsByUserAndMechanic(User user, Mechanic mechanic);

    long countByMechanic(Mechanic mechanic);

    Page<Review> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.mechanic.id = :mechanicId")
    Double averageRatingByMechanic(@Param("mechanicId") Long mechanicId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.createdAt >= :since")
    long countReviewsSince(@Param("since") LocalDateTime since);

    @Query("SELECT r FROM Review r WHERE r.mechanic.id = :mechanicId ORDER BY r.createdAt DESC")
    List<Review> findTopByMechanicIdOrderByCreatedAtDesc(@Param("mechanicId") Long mechanicId, Pageable pageable);
}
