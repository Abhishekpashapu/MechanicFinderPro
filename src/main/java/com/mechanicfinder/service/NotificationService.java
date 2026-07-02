package com.mechanicfinder.service;

import com.mechanicfinder.dto.NotificationDto;
import com.mechanicfinder.dto.NotificationPreferenceDto;
import com.mechanicfinder.dto.UnreadCountDto;
import com.mechanicfinder.entity.*;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.NotificationPreferenceRepository;
import com.mechanicfinder.repository.NotificationRepository;
import com.mechanicfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationPreferenceRepository preferenceRepository;
    private final UserRepository userRepository;
    private final SmsService smsService;
    private final EmailService emailService;
    private final PushNotificationService pushNotificationService;

    // =========================================================================
    // CREATE & SEND NOTIFICATION
    // =========================================================================

    @Transactional
    public NotificationDto createAndSend(Notification notification) {
        // Save to DB
        notification.setStatus(Notification.NotificationStatus.PENDING);
        notification.setSentAt(LocalDateTime.now());
        Notification saved = notificationRepository.save(notification);

        NotificationDto dto = toDto(saved);

        // Send via appropriate channel
        boolean sent = routeNotification(saved);

        // Update status
        if (sent) {
            saved.setStatus(Notification.NotificationStatus.SENT);
        } else {
            saved.setStatus(Notification.NotificationStatus.FAILED);
        }
        notificationRepository.save(saved);

        // Push in-app notification via WebSocket
        dto.setStatus(saved.getStatus().name());
        pushNotificationService.sendToUser(notification.getUser().getId(), dto);

        log.info("Notification sent to user {}: type={} channel={} status={}",
                notification.getUser().getId(), notification.getType(), notification.getChannel(), saved.getStatus());

        return toDto(saved);
    }

    private boolean routeNotification(Notification notification) {
        User user = notification.getUser();
        String message = buildMessage(notification);

        return switch (notification.getChannel()) {
            case SMS -> smsService.sendSms(user.getPhone(), message);
            case EMAIL -> emailService.sendEmail(user.getEmail(), notification.getTitle(), message);
            case PUSH, IN_APP -> true; // Handled via WebSocket separately
        };
    }

    private String buildMessage(Notification n) {
        String msg = n.getMessage();
        if (msg != null && !msg.isBlank()) return msg;
        return n.getTitle();
    }

    // =========================================================================
    // CONVENIENCE: Create typed notifications
    // =========================================================================

    @Transactional
    public NotificationDto sendBookingNotification(
            User user, Notification.NotificationType type,
            Notification.NotificationChannel channel,
            String title, String message,
            Long bookingId) {

        Notification n = Notification.builder()
                .user(user)
                .type(type)
                .channel(channel)
                .title(title)
                .message(message)
                .relatedEntityType("BOOKING")
                .relatedEntityId(bookingId)
                .build();

        return createAndSend(n);
    }

    @Transactional
    public NotificationDto sendBookingNotificationToAllChannels(
            User user, Notification.NotificationType type,
            String title, String message,
            Long bookingId) {

        // Check preferences
        NotificationPreference prefs = getOrCreatePreference(user);

        NotificationDto result = null;

        // In-app always
        result = sendBookingNotification(user, type, Notification.NotificationChannel.IN_APP, title, message, bookingId);

        // SMS
        if (prefs.getSmsEnabled() && user.getPhone() != null) {
            sendBookingNotification(user, type, Notification.NotificationChannel.SMS, title, message, bookingId);
        }

        // Email
        if (prefs.getEmailEnabled() && user.getEmail() != null) {
            sendBookingNotification(user, type, Notification.NotificationChannel.EMAIL, title, message, bookingId);
        }

        // Push
        if (prefs.getPushEnabled()) {
            sendBookingNotification(user, type, Notification.NotificationChannel.PUSH, title, message, bookingId);
        }

        return result; // return the in-app notification
    }

    // =========================================================================
    // READ NOTIFICATIONS (by email from Principal)
    // =========================================================================

    public Page<NotificationDto> getUserNotificationsByEmail(String email, int page, int size) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Pageable pageable = PageRequest.of(page, size);
        return notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(this::toDto);
    }

    public UnreadCountDto getUnreadCountByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        long count = notificationRepository.countByUserAndIsReadFalse(user);
        return new UnreadCountDto(count);
    }

    // =========================================================================
    // MARK AS READ (by email)
    // =========================================================================

    @Transactional
    public void markAsReadByEmail(Long notificationId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        int updated = notificationRepository.markAsRead(notificationId, user, LocalDateTime.now());
        if (updated == 0) {
            throw new BadRequestException("Notification not found or already read");
        }
    }

    @Transactional
    public void markAllAsReadByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        notificationRepository.markAllAsRead(user, LocalDateTime.now());
    }

    // =========================================================================
    // PREFERENCES (by email)
    // =========================================================================

    public NotificationPreferenceDto getPreferencesByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        NotificationPreference prefs = getOrCreatePreference(user);
        return toPrefDto(prefs);
    }

    @Transactional
    public NotificationPreferenceDto updatePreferencesByEmail(String email, NotificationPreferenceDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        NotificationPreference prefs = getOrCreatePreference(user);

        if (dto.getSmsEnabled() != null) prefs.setSmsEnabled(dto.getSmsEnabled());
        if (dto.getEmailEnabled() != null) prefs.setEmailEnabled(dto.getEmailEnabled());
        if (dto.getPushEnabled() != null) prefs.setPushEnabled(dto.getPushEnabled());
        if (dto.getBookingUpdates() != null) prefs.setBookingUpdates(dto.getBookingUpdates());
        if (dto.getBookingReminders() != null) prefs.setBookingReminders(dto.getBookingReminders());
        if (dto.getMechanicNotifications() != null) prefs.setMechanicNotifications(dto.getMechanicNotifications());
        if (dto.getPromotions() != null) prefs.setPromotions(dto.getPromotions());

        preferenceRepository.save(prefs);
        return toPrefDto(prefs);
    }

    private NotificationPreference getOrCreatePreference(User user) {
        return preferenceRepository.findByUser(user)
                .orElseGet(() -> preferenceRepository.save(
                        NotificationPreference.builder().user(user).build()));
    }

    // =========================================================================
    // CONVERTERS
    // =========================================================================

    private NotificationDto toDto(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .userId(n.getUser().getId())
                .type(n.getType().name())
                .channel(n.getChannel().name())
                .title(n.getTitle())
                .message(n.getMessage())
                .relatedEntityType(n.getRelatedEntityType())
                .relatedEntityId(n.getRelatedEntityId())
                .isRead(n.getIsRead())
                .readAt(n.getReadAt() != null ? n.getReadAt().toString() : null)
                .sentAt(n.getSentAt() != null ? n.getSentAt().toString() : null)
                .status(n.getStatus().name())
                .createdAt(n.getCreatedAt() != null ? n.getCreatedAt().toString() : null)
                .build();
    }

    private NotificationPreferenceDto toPrefDto(NotificationPreference p) {
        return NotificationPreferenceDto.builder()
                .id(p.getId())
                .userId(p.getUser().getId())
                .smsEnabled(p.getSmsEnabled())
                .emailEnabled(p.getEmailEnabled())
                .pushEnabled(p.getPushEnabled())
                .bookingUpdates(p.getBookingUpdates())
                .bookingReminders(p.getBookingReminders())
                .mechanicNotifications(p.getMechanicNotifications())
                .promotions(p.getPromotions())
                .build();
    }
}
