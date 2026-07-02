package com.mechanicfinder.service;

import com.mechanicfinder.dto.PaymentDto;
import com.mechanicfinder.dto.PaymentRequest;
import com.mechanicfinder.entity.*;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.BookingRepository;
import com.mechanicfinder.repository.MechanicRepository;
import com.mechanicfinder.repository.PaymentRepository;
import com.mechanicfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final MechanicRepository mechanicRepository;
    private final InvoiceService invoiceService;
    private final NotificationService notificationService;

    private static final DateTimeFormatter RECEIPT_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    // =========================================================================
    // PROCESS PAYMENT
    // =========================================================================

    @Transactional
    public PaymentDto processPayment(String userEmail, PaymentRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("This booking does not belong to you");
        }

        // Check if already paid
        if (paymentRepository.existsByBookingAndPaymentStatus(booking, Payment.PaymentStatus.COMPLETED)) {
            throw new BadRequestException("This booking already has a completed payment");
        }

        // Validate payment method
        Payment.PaymentMethod method;
        try {
            method = Payment.PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid payment method: " + request.getPaymentMethod());
        }

        // Validate method-specific fields
        validatePaymentFields(method, request);

        // Generate transaction and receipt IDs
        String transactionId = generateTransactionId();
        String receiptNumber = generateReceiptNumber();

        // Build payment entity
        Payment.PaymentBuilder builder = Payment.builder()
                .booking(booking)
                .user(user)
                .mechanic(booking.getMechanic())
                .amount(request.getAmount() != null ? request.getAmount() : BigDecimal.ZERO)
                .paymentMethod(method)
                .paymentStatus(Payment.PaymentStatus.PENDING)
                .transactionId(transactionId)
                .receiptNumber(receiptNumber)
                .notes(request.getNotes());

        // Method-specific fields
        if (method == Payment.PaymentMethod.UPI) {
            builder.upiId(request.getUpiId());
        } else if (method == Payment.PaymentMethod.CARD) {
            builder.cardLastFour(request.getCardLastFour());
            builder.cardHolderName(request.getCardHolderName());
            builder.cardType(request.getCardType());
        }

        Payment payment = builder.build();

        // Simulate payment processing (always succeeds in demo)
        boolean paymentSuccess = processPaymentWithGateway(method, request);

        if (paymentSuccess) {
            payment.setPaymentStatus(Payment.PaymentStatus.COMPLETED);
            payment.setPaidAt(LocalDateTime.now());

            // Update booking status
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            log.info("Payment {} completed for booking {} via {}",
                    transactionId, booking.getId(), method);
        } else {
            payment.setPaymentStatus(Payment.PaymentStatus.FAILED);
            log.warn("Payment {} failed for booking {} via {}",
                    transactionId, booking.getId(), method);
        }

        Payment saved = paymentRepository.save(payment);

        // Generate invoice PDF if completed
        PaymentDto dto = toDto(saved);
        if (saved.getPaymentStatus() == Payment.PaymentStatus.COMPLETED) {
            try {
                String invoiceUrl = invoiceService.generateInvoice(saved);
                saved.setInvoiceUrl(invoiceUrl);
                paymentRepository.save(saved);
                dto.setInvoiceUrl(invoiceUrl);

                // Send notification
                String title = "Payment Successful";
                String message = String.format("Payment of ₹%s via %s for booking at %s completed. Receipt: %s",
                        saved.getAmount(), method, booking.getMechanic().getShopName(), receiptNumber);
                notificationService.sendBookingNotificationToAllChannels(
                        user, Notification.NotificationType.BOOKING_CONFIRMATION,
                        title, message, booking.getId());

            } catch (Exception e) {
                log.warn("Failed to generate invoice for payment {}: {}", saved.getId(), e.getMessage());
            }
        }

        return dto;
    }

    private void validatePaymentFields(Payment.PaymentMethod method, PaymentRequest request) {
        switch (method) {
            case UPI -> {
                if (request.getUpiId() == null || request.getUpiId().isBlank()) {
                    throw new BadRequestException("UPI ID is required for UPI payments");
                }
                if (!request.getUpiId().contains("@")) {
                    throw new BadRequestException("Invalid UPI ID format");
                }
            }
            case CARD -> {
                if (request.getCardLastFour() == null || request.getCardLastFour().length() != 4) {
                    throw new BadRequestException("Card last 4 digits are required");
                }
                if (request.getCardHolderName() == null || request.getCardHolderName().isBlank()) {
                    throw new BadRequestException("Cardholder name is required");
                }
            }
            case CASH -> {
                // No extra validation needed
            }
        }
    }

    /**
     * Demo payment gateway simulation — always succeeds.
     */
    private boolean processPaymentWithGateway(Payment.PaymentMethod method, PaymentRequest request) {
        log.info("💳 [PAYMENT DEMO] Processing {} payment for booking {}...", method, request.getBookingId());
        // In production: integrate with Razorpay (UPI), Stripe (Card), etc.
        return true;
    }

    // =========================================================================
    // PAYMENT HISTORY
    // =========================================================================

    public Page<PaymentDto> getUserPayments(String email, int page, int size) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Pageable pageable = PageRequest.of(page, size);
        return paymentRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(this::toDto);
    }

    public PaymentDto getPaymentById(String email, Long paymentId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));

        if (!payment.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied");
        }
        return toDto(payment);
    }

    public PaymentDto getPaymentByBooking(String email, Long bookingId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied");
        }

        Payment payment = paymentRepository.findByBooking(booking)
                .orElseThrow(() -> new ResourceNotFoundException("No payment found for this booking"));
        return toDto(payment);
    }

    // =========================================================================
    // HELPERS
    // =========================================================================

    private String generateTransactionId() {
        return "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private String generateReceiptNumber() {
        return "RCP" + LocalDateTime.now().format(RECEIPT_FMT) + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private PaymentDto toDto(Payment p) {
        return PaymentDto.builder()
                .id(p.getId())
                .bookingId(p.getBooking().getId())
                .userId(p.getUser().getId())
                .userFullName(p.getUser().getFullName())
                .mechanicId(p.getMechanic().getId())
                .mechanicShopName(p.getMechanic().getShopName())
                .amount(p.getAmount())
                .paymentMethod(p.getPaymentMethod().name())
                .paymentStatus(p.getPaymentStatus().name())
                .transactionId(p.getTransactionId())
                .upiId(p.getUpiId())
                .upiTransactionRef(p.getUpiTransactionRef())
                .cardLastFour(p.getCardLastFour())
                .cardHolderName(p.getCardHolderName())
                .cardType(p.getCardType())
                .receiptNumber(p.getReceiptNumber())
                .invoiceUrl(p.getInvoiceUrl())
                .notes(p.getNotes())
                .paidAt(p.getPaidAt() != null ? p.getPaidAt().toString() : null)
                .createdAt(p.getCreatedAt() != null ? p.getCreatedAt().toString() : null)
                .build();
    }
}
