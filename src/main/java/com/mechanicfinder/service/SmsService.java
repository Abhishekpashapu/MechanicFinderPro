package com.mechanicfinder.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * SMS Service — demo mode. Logs messages to console.
 * In production, integrate with Twilio, AWS SNS, or similar.
 */
@Service
@Slf4j
public class SmsService {

    @Value("${app.sms.demo:true}")
    private boolean demoMode;

    public boolean sendSms(String phoneNumber, String message) {
        if (demoMode) {
            log.info("📱 [SMS DEMO] To: {} | Message: {}", phoneNumber, message);
            return true;
        }
        // Production integration placeholder
        log.warn("SMS gateway not configured. Falling back to demo mode.");
        return false;
    }

    public boolean sendBookingConfirmationSms(String phoneNumber, String shopName, String date) {
        String msg = String.format(
                "✅ Booking confirmed at %s on %s. Thank you for choosing MechanicFinderPro!",
                shopName, date);
        return sendSms(phoneNumber, msg);
    }

    public boolean sendBookingReminderSms(String phoneNumber, String shopName, String date, String time) {
        String msg = String.format(
                "⏰ Reminder: You have a booking at %s on %s at %s. - MechanicFinderPro",
                shopName, date, time);
        return sendSms(phoneNumber, msg);
    }

    public boolean sendStatusUpdateSms(String phoneNumber, String shopName, String status) {
        String msg = String.format(
                "🔄 Booking at %s is now: %s. - MechanicFinderPro",
                shopName, status);
        return sendSms(phoneNumber, msg);
    }
}
