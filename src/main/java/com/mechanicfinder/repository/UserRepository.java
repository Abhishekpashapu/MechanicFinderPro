package com.mechanicfinder.repository;

import com.mechanicfinder.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByPhone(String phone);

    Optional<User> findByRefreshToken(String refreshToken);

    Boolean existsByEmail(String email);

    Boolean existsByPhone(String phone);

    Optional<User> findByEmailAndActiveTrue(String email);

    Optional<User> findByPhoneAndActiveTrue(String phone);

    Page<User> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT u FROM User u WHERE " +
           "(:search IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR u.phone LIKE CONCAT('%', :search, '%')) " +
           "ORDER BY u.createdAt DESC")
    Page<User> searchUsers(@Param("search") String search, Pageable pageable);

    long countByActiveTrue();

    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :since")
    long countNewUsersSince(@Param("since") java.time.LocalDateTime since);
}
