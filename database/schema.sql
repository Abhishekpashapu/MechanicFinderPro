-- =============================================================================
-- MechanicFinderPro Database Schema
-- =============================================================================

CREATE DATABASE IF NOT EXISTS mechanicfinder
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE mechanicfinder;

-- =============================================================================
-- USERS TABLE
-- =============================================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    address VARCHAR(500),
    profile_picture_url VARCHAR(255),

    -- OTP & Phone Login Fields
    otp VARCHAR(6),
    otp_generated_at DATETIME,
    phone_verified BOOLEAN NOT NULL DEFAULT FALSE,

    -- Session / Remember Me Fields
    refresh_token VARCHAR(512),
    refresh_token_expiry DATETIME,
    last_login_at DATETIME,
    last_login_ip VARCHAR(45),

    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_email (email),
    INDEX idx_user_phone (phone),
    INDEX idx_user_refresh_token (refresh_token),
    INDEX idx_user_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- USER ROLES TABLE
-- =============================================================================
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    PRIMARY KEY (user_id, role),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_roles_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- MECHANICS TABLE
-- =============================================================================
CREATE TABLE IF NOT EXISTS mechanics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shop_name VARCHAR(100) NOT NULL,
    owner_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    alternate_phone VARCHAR(100),
    specialty VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(100),
    address VARCHAR(500) NOT NULL,
    landmark VARCHAR(255),
    latitude DOUBLE NOT NULL DEFAULT 0.0,
    longitude DOUBLE NOT NULL DEFAULT 0.0,
    description VARCHAR(500),
    shop_image_url VARCHAR(255),
    average_rating DOUBLE NOT NULL DEFAULT 0.0,
    total_reviews INT NOT NULL DEFAULT 0,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    working_hours_start VARCHAR(50),
    working_hours_end VARCHAR(50),
    services_offered VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_mechanic_specialty (specialty),
    INDEX idx_mechanic_city_state (city, state),
    INDEX idx_mechanic_rating (average_rating),
    INDEX idx_mechanic_active (active),
    INDEX idx_mechanic_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- BOOKINGS TABLE
-- =============================================================================
CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    mechanic_id BIGINT NOT NULL,
    booking_date DATETIME NOT NULL,
    description VARCHAR(500),
    vehicle_model VARCHAR(100),
    vehicle_number VARCHAR(20),
    vehicle_type VARCHAR(50),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (mechanic_id) REFERENCES mechanics(id) ON DELETE CASCADE,
    INDEX idx_booking_user (user_id),
    INDEX idx_booking_mechanic (mechanic_id),
    INDEX idx_booking_status (status),
    INDEX idx_booking_date (booking_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- REVIEWS TABLE
-- =============================================================================
CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    mechanic_id BIGINT NOT NULL,
    rating INT NOT NULL DEFAULT 5,
    comment VARCHAR(1000),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (mechanic_id) REFERENCES mechanics(id) ON DELETE CASCADE,
    INDEX idx_review_mechanic (mechanic_id),
    INDEX idx_review_user (user_id),
    CONSTRAINT chk_rating CHECK (rating >= 1 AND rating <= 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- SEED DATA
-- =============================================================================

-- Admin User (password: admin123 -> BCrypt hash)
INSERT INTO users (full_name, email, phone, password, address, active)
VALUES ('Admin User', 'admin@mechanicfinder.com', '+919999999999',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'Admin Office, Main Street, Mumbai', TRUE);

INSERT INTO user_roles (user_id, role) VALUES (1, 'ROLE_ADMIN');
INSERT INTO user_roles (user_id, role) VALUES (1, 'ROLE_USER');

-- Sample User (password: user123)
INSERT INTO users (full_name, email, phone, password, address, active)
VALUES ('John Doe', 'user@mechanicfinder.com', '+919876543210',
        '$2a$10$YgYqLqXqXqXqLqXqLqXqXeYgYqLqXqLqXqLqXqLqXqLqXqLqXqLq',
        '123 Park Avenue, Bangalore', TRUE);

INSERT INTO user_roles (user_id, role) VALUES (2, 'ROLE_USER');

-- Sample Mechanics
INSERT INTO mechanics (shop_name, owner_name, email, phone, specialty, city, state, address,
                       average_rating, total_reviews, available, verified, working_hours_start, working_hours_end, services_offered)
VALUES
('Raj Auto Garage', 'Rajesh Kumar', 'raj@garage.com', '+919811223344',
 'Engine Repair', 'Mumbai', 'Maharashtra', '12, Industrial Area, Andheri East, Mumbai',
 4.5, 28, TRUE, TRUE, '09:00', '19:00', 'Engine Repair, Oil Change, Brake Service'),

('Priya Car Care', 'Priya Sharma', 'priya@carcare.com', '+919822334455',
 'AC Service', 'Bangalore', 'Karnataka', '45, MG Road, Indiranagar, Bangalore',
 4.8, 42, TRUE, TRUE, '08:00', '20:00', 'AC Service, Electrical, General Service'),

('Singh Motors', 'Amar Singh', 'singh@motors.com', '+919833445566',
 'Transmission', 'Delhi', 'Delhi', '78, Lajpat Nagar, New Delhi',
 4.2, 15, TRUE, FALSE, '10:00', '18:00', 'Transmission, Clutch, Gearbox'),

('Quick Fix Garage', 'Suresh Patel', 'quick@fix.com', '+919844556677',
 'Tire & Wheel', 'Ahmedabad', 'Gujarat', '22, Satellite Road, Ahmedabad',
 4.6, 35, TRUE, TRUE, '08:30', '21:00', 'Tire Repair, Wheel Alignment, Balancing'),

('Tech Auto Solutions', 'Arun Nair', 'tech@auto.com', '+919855667788',
 'Diagnostics', 'Chennai', 'Tamil Nadu', '5, Mount Road, Chennai',
 4.9, 51, TRUE, TRUE, '09:00', '18:00', 'Diagnostics, ECU Tuning, Electrical'),

('Green Garage', 'Meera Iyer', 'green@garage.com', '+919866778899',
 'EV Service', 'Pune', 'Maharashtra', '33, Baner Road, Pune',
 4.7, 19, TRUE, TRUE, '09:30', '18:30', 'EV Battery, Motor Service, Software Update');
