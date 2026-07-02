package com.mechanicfinder.controller;

import com.mechanicfinder.dto.NotificationDto;
import com.mechanicfinder.dto.NotificationPreferenceDto;
import com.mechanicfinder.dto.UnreadCountDto;
import com.mechanicfinder.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notifications", description = "Notification management endpoints")
public class NotificationController {

    private final NotificationService notificationService;

    // =========================================================================
    // NOTIFICATIONS
    // =========================================================================

    @GetMapping
    @Operation(summary = "Get user notifications", description = "Returns paginated notifications for the authenticated user")
    public ResponseEntity<Page<NotificationDto>> getNotifications(
            Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
                notificationService.getUserNotificationsByEmail(principal.getName(), page, size));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Get unread notification count")
    public ResponseEntity<UnreadCountDto> getUnreadCount(Principal principal) {
        return ResponseEntity.ok(
                notificationService.getUnreadCountByEmail(principal.getName()));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<Void> markAsRead(
            Principal principal,
            @PathVariable Long id) {
        notificationService.markAsReadByEmail(id, principal.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    public ResponseEntity<Void> markAllAsRead(Principal principal) {
        notificationService.markAllAsReadByEmail(principal.getName());
        return ResponseEntity.ok().build();
    }

    // =========================================================================
    // PREFERENCES
    // =========================================================================

    @GetMapping("/preferences")
    @Operation(summary = "Get notification preferences")
    public ResponseEntity<NotificationPreferenceDto> getPreferences(Principal principal) {
        return ResponseEntity.ok(
                notificationService.getPreferencesByEmail(principal.getName()));
    }

    @PutMapping("/preferences")
    @Operation(summary = "Update notification preferences")
    public ResponseEntity<NotificationPreferenceDto> updatePreferences(
            Principal principal,
            @Valid @RequestBody NotificationPreferenceDto dto) {
        return ResponseEntity.ok(
                notificationService.updatePreferencesByEmail(principal.getName(), dto));
    }
}
