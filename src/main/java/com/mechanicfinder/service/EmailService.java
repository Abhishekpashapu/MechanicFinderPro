package com.mechanicfinder.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

/**
 * Email Service — sends transactional emails.
 * Falls back to demo logging if mail sender is not configured.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.email.demo:true}")
    private boolean demoMode;

    @Value("${spring.mail.username:noreply@mechanicfinder.com}")
    private String fromEmail;

    public boolean sendEmail(String to, String subject, String text) {
        if (demoMode || mailSender == null) {
            log.info("📧 [EMAIL DEMO] To: {} | Subject: {} | Body: {}", to, subject, text);
            return true;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromEmail);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(text);
            mailSender.send(msg);
            log.info("Email sent to {}: {}", to, subject);
            return true;
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            return false;
        }
    }

    public boolean sendHtmlEmail(String to, String subject, String htmlContent) {
        if (demoMode || mailSender == null) {
            log.info("📧 [EMAIL DEMO HTML] To: {} | Subject: {} | HTML length: {} chars",
                    to, subject, htmlContent.length());
            return true;
        }
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(msg);
            log.info("HTML email sent to {}: {}", to, subject);
            return true;
        } catch (MessagingException e) {
            log.error("Failed to send HTML email to {}: {}", to, e.getMessage());
            return false;
        }
    }

    public boolean sendBookingConfirmationEmail(String to, String userName, String shopName, String date, String service, String status) {
        Context ctx = new Context();
        ctx.setVariable("userName", userName);
        ctx.setVariable("shopName", shopName);
        ctx.setVariable("date", date);
        ctx.setVariable("service", service);
        ctx.setVariable("status", status);

        String html = templateEngine.process("email/booking-confirmation", ctx);
        return sendHtmlEmail(to, "Booking Confirmed at " + shopName, html);
    }

    public boolean sendBookingStatusEmail(String to, String userName, String shopName, String status, String bookingId) {
        Context ctx = new Context();
        ctx.setVariable("userName", userName);
        ctx.setVariable("shopName", shopName);
        ctx.setVariable("status", status);
        ctx.setVariable("bookingId", bookingId);

        String html = templateEngine.process("email/booking-status", ctx);
        return sendHtmlEmail(to, "Booking Update: " + status + " at " + shopName, html);
    }

    public boolean sendBookingReminderEmail(String to, String userName, String shopName, String date, String time) {
        Context ctx = new Context();
        ctx.setVariable("userName", userName);
        ctx.setVariable("shopName", shopName);
        ctx.setVariable("date", date);
        ctx.setVariable("time", time);

        String html = templateEngine.process("email/booking-reminder", ctx);
        return sendHtmlEmail(to, "Reminder: Booking at " + shopName + " tomorrow", html);
    }
}
