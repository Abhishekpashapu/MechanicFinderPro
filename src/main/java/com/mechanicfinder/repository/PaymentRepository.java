package com.mechanicfinder.repository;

import com.mechanicfinder.entity.Booking;
import com.mechanicfinder.entity.Mechanic;
import com.mechanicfinder.entity.Payment;
import com.mechanicfinder.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Page<Payment> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    Page<Payment> findByMechanicOrderByCreatedAtDesc(Mechanic mechanic, Pageable pageable);
    Optional<Payment> findByBooking(Booking booking);
    Optional<Payment> findByTransactionId(String transactionId);
    Optional<Payment> findByReceiptNumber(String receiptNumber);
    long countByUserAndPaymentStatus(User user, Payment.PaymentStatus status);
    boolean existsByBookingAndPaymentStatus(Booking booking, Payment.PaymentStatus status);
}
