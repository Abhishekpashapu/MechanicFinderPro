package com.mechanicfinder.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Scheduled service for sending booking reminders and other periodic notifications.
 * Runs every 6 hours to check for tomorrow's bookings needing reminders.
 */
@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class NotificationScheduleService {

    private final BookingNotificationService bookingNotificationService;

    /**
     * Runs at 8:00 AM and 2:00 PM daily to send reminders for next day's bookings.
     */
    @Scheduled(cron = "0 0 8,14 * * *")
    public void sendBookingReminders() {
        log.info("🔔 Starting booking reminder check...");
        try {
            var bookings = bookingNotificationService.findBookingsNeedingReminder();
            log.info("Found {} bookings needing reminder", bookings.size());
            for (var booking : bookings) {
                try {
                    bookingNotificationService.sendBookingReminder(booking);
                } catch (Exception e) {
                    log.error("Failed to send reminder for booking {}: {}", booking.getId(), e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("Error in booking reminder schedule", e);
        }
    }

    /**
     * Every hour, log notification stats for monitoring.
     */
    @Scheduled(fixedRate = 3600000)
    public void logNotificationStats() {
        log.debug("Notification scheduler is active");
    }
}
