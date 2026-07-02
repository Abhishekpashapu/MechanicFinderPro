package com.mechanicfinder.service;

import com.mechanicfinder.dto.NotificationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * Push notification service via WebSocket (STOMP).
 * Sends real-time notifications to connected clients.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PushNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendToUser(Long userId, NotificationDto notification) {
        try {
            String destination = "/queue/notifications";
            messagingTemplate.convertAndSendToUser(
                    userId.toString(),
                    destination,
                    notification
            );
            log.debug("Push notification sent to user {}: {}", userId, notification.getTitle());
        } catch (Exception e) {
            log.warn("Failed to send push notification to user {}: {}", userId, e.getMessage());
        }
    }

    public void sendToTopic(String topic, NotificationDto notification) {
        try {
            messagingTemplate.convertAndSend("/topic/" + topic, notification);
        } catch (Exception e) {
            log.warn("Failed to send push to topic {}: {}", topic, e.getMessage());
        }
    }

    public void sendBookingUpdate(Long userId, NotificationDto notification) {
        sendToUser(userId, notification);
        sendToTopic("bookings", notification);
    }
}
