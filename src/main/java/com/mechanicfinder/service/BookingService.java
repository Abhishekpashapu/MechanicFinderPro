package com.mechanicfinder.service;

import com.mechanicfinder.dto.BookingDto;
import com.mechanicfinder.entity.*;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.BookingRepository;
import com.mechanicfinder.repository.MechanicRepository;
import com.mechanicfinder.repository.PaymentRepository;
import com.mechanicfinder.repository.UserRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final MechanicRepository mechanicRepository;
    private final BookingNotificationService bookingNotificationService;
    private final PaymentRepository paymentRepository;

    public Page<BookingDto> getUserBookings(String email, int page, int size) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Pageable pageable = PageRequest.of(page, size);
        return bookingRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(this::toDto);
    }

    public Page<BookingDto> getMechanicBookings(Long mechanicId, int page, int size) {
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));
        Pageable pageable = PageRequest.of(page, size);
        return bookingRepository.findByMechanicOrderByCreatedAtDesc(mechanic, pageable)
                .map(this::toDto);
    }

    public BookingDto getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        return toDto(booking);
    }

    @Transactional
    public BookingDto createBooking(String userEmail, BookingDto dto) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Mechanic mechanic = mechanicRepository.findById(dto.getMechanicId())
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));

        if (!mechanic.getActive() || !mechanic.getAvailable()) {
            throw new BadRequestException("Mechanic is not currently available");
        }

        Booking booking = Booking.builder()
                .user(user)
                .mechanic(mechanic)
                .bookingDate(dto.getBookingDate())
                .description(dto.getDescription())
                .vehicleModel(dto.getVehicleModel())
                .vehicleNumber(dto.getVehicleNumber())
                .vehicleType(dto.getVehicleType())
                .status(BookingStatus.PENDING)
                .build();

        Booking saved = bookingRepository.save(booking);
        log.info("Booking created with id: {} for user: {} with mechanic: {}",
                saved.getId(), user.getEmail(), mechanic.getShopName());

        // Send booking confirmation notification
        try {
            bookingNotificationService.sendBookingConfirmation(saved);
        } catch (Exception e) {
            log.warn("Failed to send booking confirmation notification: {}", e.getMessage());
        }

        return toDto(saved);
    }

    @Transactional
    public BookingDto updateBookingStatus(Long id, String status) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        BookingStatus newStatus;
        try {
            newStatus = BookingStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status: " + status);
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Cannot update a cancelled booking");
        }
        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BadRequestException("Cannot update a completed booking");
        }

        String oldStatus = booking.getStatus().name();
        booking.setStatus(newStatus);
        Booking saved = bookingRepository.save(booking);
        log.info("Booking {} status updated to: {}", id, newStatus);

        // Send booking status update notification
        try {
            bookingNotificationService.sendBookingStatusUpdate(saved, oldStatus);
        } catch (Exception e) {
            log.warn("Failed to send booking status notification: {}", e.getMessage());
        }

        return toDto(saved);
    }

    @Transactional
    public void cancelBooking(Long id, String userEmail) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new BadRequestException("You can only cancel your own bookings");
        }

        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new BadRequestException("Cannot cancel a completed booking");
        }

        String oldStatus = booking.getStatus().name();
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setActive(false);
        Booking saved = bookingRepository.save(booking);
        log.info("Booking {} cancelled by user: {}", id, userEmail);

        // Send cancellation notification
        try {
            bookingNotificationService.sendBookingStatusUpdate(saved, oldStatus);
        } catch (Exception e) {
            log.warn("Failed to send cancellation notification: {}", e.getMessage());
        }
    }

    private BookingDto toDto(Booking booking) {
        boolean paid = paymentRepository.existsByBookingAndPaymentStatus(
                booking, Payment.PaymentStatus.COMPLETED);
        BigDecimal cost = paymentRepository.findByBooking(booking)
                .map(Payment::getAmount)
                .orElse(BigDecimal.ZERO);
        return BookingDto.builder()
                .id(booking.getId())
                .userId(booking.getUser().getId())
                .userFullName(booking.getUser().getFullName())
                .userEmail(booking.getUser().getEmail())
                .userPhone(booking.getUser().getPhone())
                .mechanicId(booking.getMechanic().getId())
                .mechanicShopName(booking.getMechanic().getShopName())
                .mechanicSpecialty(booking.getMechanic().getSpecialty())
                .mechanicCity(booking.getMechanic().getCity())
                .bookingDate(booking.getBookingDate())
                .description(booking.getDescription())
                .vehicleModel(booking.getVehicleModel())
                .vehicleNumber(booking.getVehicleNumber())
                .vehicleType(booking.getVehicleType())
                .status(booking.getStatus().name())
                .paid(paid)
                .cost(cost)
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}
