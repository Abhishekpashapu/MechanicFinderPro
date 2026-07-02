-- =============================================================================
-- V7: Add user profile tables (saved vehicles, favorite mechanics, settings, bio)
-- =============================================================================

-- Add bio column to users
ALTER TABLE users
    ADD COLUMN bio VARCHAR(500) DEFAULT NULL AFTER profile_picture_url;

-- -------------------------------------------------------
-- Saved Vehicles
-- -------------------------------------------------------
CREATE TABLE saved_vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    vehicle_type VARCHAR(10) NOT NULL COMMENT 'BIKE or CAR',
    company_name VARCHAR(100) NOT NULL,
    model_name VARCHAR(100) NOT NULL,
    variant_name VARCHAR(100) DEFAULT NULL,
    registration_number VARCHAR(20) DEFAULT NULL,
    is_primary TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sv_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_sv_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -------------------------------------------------------
-- Favorite Mechanics
-- -------------------------------------------------------
CREATE TABLE favorite_mechanics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    mechanic_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fav_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_fav_mechanic FOREIGN KEY (mechanic_id) REFERENCES mechanics(id),
    UNIQUE KEY uk_fav_user_mechanic (user_id, mechanic_id),
    INDEX idx_fav_user (user_id),
    INDEX idx_fav_mechanic (mechanic_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -------------------------------------------------------
-- User Settings
-- -------------------------------------------------------
CREATE TABLE user_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    theme VARCHAR(10) NOT NULL DEFAULT 'DARK',
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    email_notifications TINYINT(1) NOT NULL DEFAULT 1,
    sms_notifications TINYINT(1) NOT NULL DEFAULT 1,
    push_notifications TINYINT(1) NOT NULL DEFAULT 1,
    booking_reminders TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_us_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
