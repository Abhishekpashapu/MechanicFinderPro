-- =============================================================================
-- V4: Add Mechanic Details - Services, Availability, Experience, Home Service
-- =============================================================================

-- 1. Add new columns to mechanics table
ALTER TABLE mechanics
    ADD COLUMN IF NOT EXISTS experience_years INT DEFAULT 0,
    ADD COLUMN IF NOT EXISTS home_service_available BOOLEAN DEFAULT FALSE;

-- 2. Create mechanic_services table
CREATE TABLE IF NOT EXISTS mechanic_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mechanic_id BIGINT NOT NULL,
    service_name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    price DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    duration_minutes INT DEFAULT 60,
    category VARCHAR(100),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_mechanic_service_mechanic FOREIGN KEY (mechanic_id) REFERENCES mechanics(id) ON DELETE CASCADE,
    INDEX idx_mechanic_service_mechanic (mechanic_id),
    INDEX idx_mechanic_service_category (category)
);

-- 3. Create mechanic_availability table
CREATE TABLE IF NOT EXISTS mechanic_availability (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    mechanic_id BIGINT NOT NULL,
    day_of_week VARCHAR(10) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    CONSTRAINT fk_mechanic_avail_mechanic FOREIGN KEY (mechanic_id) REFERENCES mechanics(id) ON DELETE CASCADE,
    INDEX idx_mechanic_avail_mechanic (mechanic_id),
    INDEX idx_mechanic_avail_day (day_of_week)
);

-- 4. Seed services for existing mechanics
INSERT INTO mechanic_services (mechanic_id, service_name, description, price, duration_minutes, category)
SELECT m.id, 'General Inspection', 'Complete vehicle health checkup', 499.00, 30, 'Inspection'
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_services ms WHERE ms.mechanic_id = m.id
);

INSERT INTO mechanic_services (mechanic_id, service_name, description, price, duration_minutes, category)
SELECT m.id, 'Oil Change', 'Engine oil change with filter replacement', 999.00, 45, 'Maintenance'
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_services ms WHERE ms.mechanic_id = m.id AND ms.service_name = 'Oil Change'
);

INSERT INTO mechanic_services (mechanic_id, service_name, description, price, duration_minutes, category)
SELECT m.id, 'Brake Service', 'Brake pad inspection and replacement', 1499.00, 60, 'Safety'
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_services ms WHERE ms.mechanic_id = m.id AND ms.service_name = 'Brake Service'
);

INSERT INTO mechanic_services (mechanic_id, service_name, description, price, duration_minutes, category)
SELECT m.id, 'Engine Diagnostics', 'Computerized engine diagnostics and troubleshooting', 799.00, 45, 'Diagnostics'
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_services ms WHERE ms.mechanic_id = m.id AND ms.service_name = 'Engine Diagnostics'
);

INSERT INTO mechanic_services (mechanic_id, service_name, description, price, duration_minutes, category)
SELECT m.id, 'Tire Rotation & Alignment', 'Tire rotation, balancing, and wheel alignment', 699.00, 40, 'Tires'
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_services ms WHERE ms.mechanic_id = m.id AND ms.service_name = 'Tire Rotation'
);

-- 5. Seed availability for existing mechanics (Mon-Sat, 9AM-6PM)
INSERT INTO mechanic_availability (mechanic_id, day_of_week, start_time, end_time, is_available)
SELECT m.id, 'MONDAY', '09:00:00', '18:00:00', TRUE
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_availability ma WHERE ma.mechanic_id = m.id AND ma.day_of_week = 'MONDAY'
);

INSERT INTO mechanic_availability (mechanic_id, day_of_week, start_time, end_time, is_available)
SELECT m.id, 'TUESDAY', '09:00:00', '18:00:00', TRUE
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_availability ma WHERE ma.mechanic_id = m.id AND ma.day_of_week = 'TUESDAY'
);

INSERT INTO mechanic_availability (mechanic_id, day_of_week, start_time, end_time, is_available)
SELECT m.id, 'WEDNESDAY', '09:00:00', '18:00:00', TRUE
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_availability ma WHERE ma.mechanic_id = m.id AND ma.day_of_week = 'WEDNESDAY'
);

INSERT INTO mechanic_availability (mechanic_id, day_of_week, start_time, end_time, is_available)
SELECT m.id, 'THURSDAY', '09:00:00', '18:00:00', TRUE
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_availability ma WHERE ma.mechanic_id = m.id AND ma.day_of_week = 'THURSDAY'
);

INSERT INTO mechanic_availability (mechanic_id, day_of_week, start_time, end_time, is_available)
SELECT m.id, 'FRIDAY', '09:00:00', '18:00:00', TRUE
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_availability ma WHERE ma.mechanic_id = m.id AND ma.day_of_week = 'FRIDAY'
);

INSERT INTO mechanic_availability (mechanic_id, day_of_week, start_time, end_time, is_available)
SELECT m.id, 'SATURDAY', '09:00:00', '14:00:00', TRUE
FROM mechanics m WHERE m.active = TRUE AND NOT EXISTS (
    SELECT 1 FROM mechanic_availability ma WHERE ma.mechanic_id = m.id AND ma.day_of_week = 'SATURDAY'
);

-- 6. Update experience_years and home_service_available for existing mechanics
UPDATE mechanics SET experience_years = 8, home_service_available = TRUE WHERE active = TRUE AND experience_years = 0;
