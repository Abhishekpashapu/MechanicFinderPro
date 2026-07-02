package com.mechanicfinder.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "notification_preferences", indexes = {
        @Index(name = "idx_notif_pref_user", columnList = "user_id", unique = true)
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(exclude = {"user"})
@ToString(exclude = {"user"})
public class NotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // Channel toggles
    @Column(name = "sms_enabled", nullable = false)
    @Builder.Default
    private Boolean smsEnabled = true;

    @Column(name = "email_enabled", nullable = false)
    @Builder.Default
    private Boolean emailEnabled = true;

    @Column(name = "push_enabled", nullable = false)
    @Builder.Default
    private Boolean pushEnabled = true;

    // Notification type toggles
    @Column(name = "booking_updates", nullable = false)
    @Builder.Default
    private Boolean bookingUpdates = true;

    @Column(name = "booking_reminders", nullable = false)
    @Builder.Default
    private Boolean bookingReminders = true;

    @Column(name = "mechanic_notifications", nullable = false)
    @Builder.Default
    private Boolean mechanicNotifications = true;

    @Column(name = "promotions", nullable = false)
    @Builder.Default
    private Boolean promotions = false;
}
