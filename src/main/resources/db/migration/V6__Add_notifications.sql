-- =============================================================================
-- V6: Add notifications and notification_preferences tables
-- =============================================================================

-- -------------------------------------------------------
-- Notifications table
-- -------------------------------------------------------
CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    type VARCHAR(30) NOT NULL COMMENT 'BOOKING_CONFIRMATION, BOOKING_STATUS_UPDATE, BOOKING_REMINDER, MECHANIC_UPDATE, REVIEW_RESPONSE, PROMOTION, SYSTEM',
    channel VARCHAR(20) NOT NULL COMMENT 'IN_APP, SMS, EMAIL, PUSH',
    title VARCHAR(200) NOT NULL,
    message VARCHAR(2000) DEFAULT NULL,
    related_entity_type VARCHAR(30) DEFAULT NULL COMMENT 'BOOKING, MECHANIC, SYSTEM',
    related_entity_id BIGINT DEFAULT NULL,
    is_read TINYINT(1) NOT NULL DEFAULT 0,
    read_at DATETIME DEFAULT NULL,
    sent_at DATETIME DEFAULT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, SENT, FAILED, READ',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_notif_user (user_id),
    INDEX idx_notif_user_read (user_id, is_read),
    INDEX idx_notif_status (status),
    INDEX idx_notif_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -------------------------------------------------------
-- Notification Preferences table
-- -------------------------------------------------------
CREATE TABLE notification_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    sms_enabled TINYINT(1) NOT NULL DEFAULT 1,
    email_enabled TINYINT(1) NOT NULL DEFAULT 1,
    push_enabled TINYINT(1) NOT NULL DEFAULT 1,
    booking_updates TINYINT(1) NOT NULL DEFAULT 1,
    booking_reminders TINYINT(1) NOT NULL DEFAULT 1,
    mechanic_notifications TINYINT(1) NOT NULL DEFAULT 1,
    promotions TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT fk_notif_pref_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_notif_pref_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
