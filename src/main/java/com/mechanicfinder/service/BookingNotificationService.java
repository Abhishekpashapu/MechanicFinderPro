package com.mechanicfinder.service;

import com.mechanicfinder.entity.*;
import com.mechanicfinder.repository.BookingRepository;
import com.mechanicfinder.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Handles booking-related notifications.
 * Called when bookings are created, updated, or about to occur.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BookingNotificationService {

    private final BookingRepository bookingRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final SmsService smsService;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    /**
     * Send booking confirmation to the user.
     */
    @Transactional
    public void sendBookingConfirmation(Booking booking) {
        User user = booking.getUser();
        String shopName = booking.getMechanic().getShopName();
        String date = booking.getBookingDate() != null
                ? booking.getBookingDate().format(DATE_FMT) : "TBD";
        String service = booking.getDescription() != null ? booking.getDescription() : "General Service";

        String title = "Booking Confirmed at " + shopName;
        String message = String.format(
                "Your booking at %s for %s on %s has been confirmed. Status: %s.",
                shopName, service, date, booking.getStatus());

        notificationService.sendBookingNotificationToAllChannels(
                user, Notification.NotificationType.BOOKING_CONFIRMATION,
                title, message, booking.getId());

        // Send HTML email
        emailService.sendBookingConfirmationEmail(
                user.getEmail(), user.getFullName(), shopName, date, service, booking.getStatus().name());

        // Send SMS
        if (user.getPhone() != null) {
            smsService.sendBookingConfirmationSms(user.getPhone(), shopName, date);
        }

        log.info("Booking confirmation sent for booking {}: {}", booking.getId(), booking.getStatus());
    }

    /**
     * Send booking status update notification.
     */
    @Transactional
    public void sendBookingStatusUpdate(Booking booking, String oldStatus) {
        User user = booking.getUser();
        String shopName = booking.getMechanic().getShopName();
        String newStatus = booking.getStatus().name();

        String title = "Booking Update at " + shopName;
        String message = String.format(
                "Your booking at %s has been updated from %s to %s.",
                shopName, oldStatus, newStatus);

        notificationService.sendBookingNotificationToAllChannels(
                user, Notification.NotificationType.BOOKING_STATUS_UPDATE,
                title, message, booking.getId());

        // Also notify mechanic if status changed
        String mechanicEmail = booking.getMechanic().getEmail();
        if (mechanicEmail != null) {
            emailService.sendEmail(mechanicEmail,
                    "Booking " + booking.getId() + " status changed",
                    "Booking #" + booking.getId() + " status changed to: " + newStatus);
        }

        log.info("Booking status update sent for booking {}: {} -> {}", booking.getId(), oldStatus, newStatus);
    }

    /**
     * Send reminder for upcoming bookings (typically called by scheduler).
     */
    @Transactional
    public void sendBookingReminder(Booking booking) {
        User user = booking.getUser();
        String shopName = booking.getMechanic().getShopName();
        String date = booking.getBookingDate() != null
                ? booking.getBookingDate().format(DATE_FMT) : "TBD";

        String title = "Reminder: Booking Tomorrow at " + shopName;
        String message = String.format(
                "Reminder: You have a booking at %s on %s. Please be on time!",
                shopName, date);

        notificationService.sendBookingNotificationToAllChannels(
                user, Notification.NotificationType.BOOKING_REMINDER,
                title, message, booking.getId());

        // SMS reminder
        if (user.getPhone() != null) {
            smsService.sendBookingReminderSms(user.getPhone(), shopName, date, "09:00 AM");
        }

        log.info("Booking reminder sent for booking {} on {}", booking.getId(), date);
    }

    /**
     * Find bookings that need reminder (tomorrow's bookings, not yet reminded today).
     */
    public List<Booking> findBookingsNeedingReminder() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        // Check we haven't already sent a reminder in the last 24h for this booking
        LocalDateTime since = LocalDateTime.now().minusHours(24);

        return bookingRepository.findAll().stream()
                .filter(b -> b.getBookingDate() != null
                        && b.getBookingDate().equals(tomorrow)
                        && b.getStatus() == BookingStatus.CONFIRMED)
                .filter(b -> {
                    long remindersSent = notificationRepository
                            .countByTypeAndStatusAndCreatedAtAfter(
                                    Notification.NotificationType.BOOKING_REMINDER,
                                    Notification.NotificationStatus.SENT,
                                    since);
                    // crude: if no reminder sent for this booking recently, include it
                    List<Notification> existing = notificationRepository
                            .findByRelatedEntityTypeAndRelatedEntityId("BOOKING", b.getId());
                    return existing.stream()
                            .noneMatch(n -> n.getType() == Notification.NotificationType.BOOKING_REMINDER
                                    && n.getCreatedAt().isAfter(since));
                })
                .toList();
    }
}
