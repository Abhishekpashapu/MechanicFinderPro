package com.mechanicfinder.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OTP Service for generating and validating one-time passwords.
 *
 * For DEMO purposes, all OTPs are "123456".
 * In production, this would integrate with SMS gateway (Twilio, AWS SNS, etc.)
 * and store hashed OTPs in Redis with TTL.
 */
@Service
@Slf4j
public class OtpService {

    /**
     * In-memory store for OTPs: phone -> otp
     * In production, use Redis with TTL.
     */
    private final Map<String, String> otpStore = new ConcurrentHashMap<>();

    /**
     * Track OTP generation attempts for rate limiting.
     */
    private final Map<String, Integer> otpAttempts = new ConcurrentHashMap<>();

    private static final int MAX_OTP_ATTEMPTS = 5;
    private static final String DEMO_OTP = "123456";

    /**
     * Generates OTP for the given phone number.
     *
     * @param phone The phone number to send OTP to.
     * @return true if OTP was generated successfully.
     */
    public boolean generateOtp(String phone) {
        String normalizedPhone = normalizePhone(phone);
        log.info("Generating OTP for phone: {}", maskPhone(normalizedPhone));

        // Rate limiting check
        Integer attempts = otpAttempts.getOrDefault(normalizedPhone, 0);
        if (attempts >= MAX_OTP_ATTEMPTS) {
            log.warn("OTP rate limit exceeded for phone: {}", maskPhone(normalizedPhone));
            return false;
        }

        // DEMO MODE: Always use "123456"
        // In production: String otp = String.format("%06d", new Random().nextInt(999999));
        String otp = DEMO_OTP;

        // Store OTP
        otpStore.put(normalizedPhone, otp);
        otpAttempts.put(normalizedPhone, attempts + 1);

        log.info("OTP for {} is: {} (DEMO MODE)", maskPhone(normalizedPhone), otp);
        return true;
    }

    /**
     * Validates the OTP for the given phone number.
     *
     * @param phone The phone number.
     * @param otp   The OTP to validate.
     * @return true if OTP is valid.
     */
    public boolean validateOtp(String phone, String otp) {
        String normalizedPhone = normalizePhone(phone);
        String storedOtp = otpStore.get(normalizedPhone);

        if (storedOtp == null) {
            log.warn("No OTP found for phone: {}", maskPhone(normalizedPhone));
            return false;
        }

        boolean isValid = storedOtp.equals(otp.trim());

        if (isValid) {
            log.info("OTP validated successfully for phone: {}", maskPhone(normalizedPhone));
            // Clear OTP after successful validation (one-time use)
            otpStore.remove(normalizedPhone);
            otpAttempts.remove(normalizedPhone);
        } else {
            log.warn("Invalid OTP for phone: {}", maskPhone(normalizedPhone));
        }

        return isValid;
    }

    /**
     * Clears OTP data for a phone number (on logout or expiry).
     */
    public void clearOtp(String phone) {
        String normalizedPhone = normalizePhone(phone);
        otpStore.remove(normalizedPhone);
        otpAttempts.remove(normalizedPhone);
        log.info("OTP data cleared for phone: {}", maskPhone(normalizedPhone));
    }

    /**
     * Normalize phone number to E.164 format.
     */
    private String normalizePhone(String phone) {
        if (phone == null) return null;
        String cleaned = phone.trim().replaceAll("[^\\d+]", "");
        if (cleaned.startsWith("+")) {
            return cleaned;
        } else if (cleaned.startsWith("00")) {
            return "+" + cleaned.substring(2);
        } else {
            // Default to India country code if no prefix
            return "+91" + cleaned;
        }
    }

    /**
     * Mask phone for logging: +919876****10
     */
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) return "****";
        return phone.substring(0, phone.length() - 4) + "****" +
               phone.substring(phone.length() - 2);
    }
}
