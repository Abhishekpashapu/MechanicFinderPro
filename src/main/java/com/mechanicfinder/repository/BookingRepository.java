package com.mechanicfinder.repository;

import com.mechanicfinder.entity.Booking;
import com.mechanicfinder.entity.BookingStatus;
import com.mechanicfinder.entity.Mechanic;
import com.mechanicfinder.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Page<Booking> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    Page<Booking> findByMechanicOrderByCreatedAtDesc(Mechanic mechanic, Pageable pageable);

    List<Booking> findByUserAndStatus(User user, BookingStatus status);

    List<Booking> findByMechanicAndBookingDateBetween(Mechanic mechanic, LocalDateTime start, LocalDateTime end);

    List<Booking> findByMechanicAndStatusAndBookingDateBetween(
            Mechanic mechanic, BookingStatus status, LocalDateTime start, LocalDateTime end);

    long countByMechanicAndStatus(Mechanic mechanic, BookingStatus status);

    long countByUserAndStatus(User user, BookingStatus status);

    Page<Booking> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE (:status IS NULL OR b.status = :status) ORDER BY b.createdAt DESC")
    Page<Booking> findByStatusFilter(@Param("status") BookingStatus status, Pageable pageable);

    long countByStatus(BookingStatus status);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.createdAt >= :since")
    long countBookingsSince(@Param("since") LocalDateTime since);

    @Query("SELECT FUNCTION('DATE', b.createdAt) as day, COUNT(b) FROM Booking b " +
           "WHERE b.createdAt >= :since GROUP BY FUNCTION('DATE', b.createdAt) ORDER BY day")
    List<Object[]> countBookingsPerDaySince(@Param("since") LocalDateTime since);
}
