package com.mechanicfinder.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_pay_booking", columnList = "booking_id"),
        @Index(name = "idx_pay_user", columnList = "user_id"),
        @Index(name = "idx_pay_mechanic", columnList = "mechanic_id"),
        @Index(name = "idx_pay_status", columnList = "payment_status"),
        @Index(name = "idx_pay_transaction", columnList = "transaction_id", unique = true)
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"booking", "user", "mechanic"})
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mechanic_id", nullable = false)
    private Mechanic mechanic;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 10)
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(unique = true, length = 100)
    private String transactionId;

    // UPI-specific
    @Column(length = 100)
    private String upiId;

    @Column(length = 50)
    private String upiTransactionRef;

    // Card-specific
    @Column(length = 4)
    private String cardLastFour;

    @Column(length = 100)
    private String cardHolderName;

    @Column(length = 20)
    private String cardType; // CREDIT, DEBIT

    // Receipt / Invoice
    @Column(unique = true, length = 30)
    private String receiptNumber;

    @Column(length = 500)
    private String invoiceUrl;

    @Column(length = 200)
    private String notes;

    private LocalDateTime paidAt;

    @Column(nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @LastModifiedDate
    private LocalDateTime updatedAt;

    public enum PaymentMethod {
        UPI, CARD, CASH
    }

    public enum PaymentStatus {
        PENDING, COMPLETED, FAILED, REFUNDED
    }
}
