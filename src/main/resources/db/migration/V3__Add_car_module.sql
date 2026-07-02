-- =============================================================================
-- V3: Add Car Module (Companies, Models, Variants, Common Problems)
-- =============================================================================

CREATE TABLE car_companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    logo_url VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE car_models (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_car_model_company FOREIGN KEY (company_id) REFERENCES car_companies(id),
    UNIQUE KEY uk_car_company_model (company_id, slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE car_variants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    model_id BIGINT NOT NULL,
    fuel_type VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_car_variant_model FOREIGN KEY (model_id) REFERENCES car_models(id),
    UNIQUE KEY uk_car_model_fuel_year (model_id, fuel_type, year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE car_common_problems (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    variant_id BIGINT NOT NULL,
    problem_name VARCHAR(200) NOT NULL,
    description TEXT,
    severity VARCHAR(20) NOT NULL DEFAULT 'medium',
    estimated_cost DECIMAL(10, 2),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_car_problem_variant FOREIGN KEY (variant_id) REFERENCES car_variants(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- SEED DATA
-- =============================================================================

-- ---- COMPANIES ----
INSERT INTO car_companies (name, slug) VALUES
('Maruti Suzuki', 'maruti-suzuki'),
('Hyundai', 'hyundai'),
('Tata Motors', 'tata-motors'),
('Mahindra', 'mahindra'),
('Honda Cars', 'honda-cars'),
('Toyota', 'toyota'),
('Ford', 'ford'),
('Volkswagen', 'volkswagen'),
('Nissan', 'nissan'),
('Renault', 'renault'),
('Kia', 'kia'),
('Škoda', 'skoda');

-- ---- MODELS (Maruti Suzuki) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(1, 'Swift', 'swift'),
(1, 'Baleno', 'baleno'),
(1, 'Wagon R', 'wagon-r'),
(1, 'Vitara Brezza', 'vitara-brezza'),
(1, 'Ertiga', 'ertiga'),
(1, 'Ciaz', 'ciaz'),
(1, 'Alto 800', 'alto-800'),
(1, 'Ignis', 'ignis');

-- ---- MODELS (Hyundai) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(2, 'Creta', 'creta'),
(2, 'i20', 'i20'),
(2, 'Verna', 'verna'),
(2, 'Venue', 'venue'),
(2, 'Tucson', 'tucson'),
(2, 'Aura', 'aura'),
(2, 'Grand i10', 'grand-i10');

-- ---- MODELS (Tata Motors) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(3, 'Nexon', 'nexon'),
(3, 'Harrier', 'harrier'),
(3, 'Punch', 'punch'),
(3, 'Tiago', 'tiago'),
(3, 'Altroz', 'altroz'),
(3, 'Safari', 'safari'),
(3, 'Curvv', 'curvv');

-- ---- MODELS (Mahindra) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(4, 'Scorpio N', 'scorpio-n'),
(4, 'XUV700', 'xuv700'),
(4, 'Thar', 'thar'),
(4, 'Bolero', 'bolero'),
(4, 'XUV300', 'xuv300'),
(4, 'Marazzo', 'marazzo');

-- ---- MODELS (Honda Cars) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(5, 'City', 'city'),
(5, 'Amaze', 'amaze'),
(5, 'WR-V', 'wr-v'),
(5, 'Elevate', 'elevate');

-- ---- MODELS (Toyota) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(6, 'Fortuner', 'fortuner'),
(6, 'Innova Crysta', 'innova-crysta'),
(6, 'Urban Cruiser Hyryder', 'urban-cruiser-hyryder'),
(6, 'Glanza', 'glanza'),
(6, 'Camry', 'camry');

-- ---- MODELS (Ford) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(7, 'EcoSport', 'ecosport'),
(7, 'Endeavour', 'endeavour'),
(7, 'Figo', 'figo'),
(7, 'Mustang', 'mustang');

-- ---- MODELS (Volkswagen) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(8, 'Taigun', 'taigun'),
(8, 'Virtus', 'virtus'),
(8, 'Polo', 'polo'),
(8, 'Tiguan', 'tiguan');

-- ---- MODELS (Nissan) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(9, 'Magnite', 'magnite'),
(9, 'Kicks', 'kicks'),
(9, 'Sunny', 'sunny');

-- ---- MODELS (Renault) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(10, 'Kiger', 'kiger'),
(10, 'Kwid', 'kwid'),
(10, 'Triber', 'triber');

-- ---- MODELS (Kia) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(11, 'Seltos', 'seltos'),
(11, 'Sonet', 'sonet'),
(11, 'Carens', 'carens'),
(11, 'EV6', 'ev6');

-- ---- MODELS (Škoda) ----
INSERT INTO car_models (company_id, name, slug) VALUES
(12, 'Kushaq', 'kushaq'),
(12, 'Slavia', 'slavia'),
(12, 'Superb', 'superb'),
(12, 'Octavia', 'octavia');

-- =============================================================================
-- VARIANTS
-- =============================================================================

-- Helper: Create variants for a model with given fuel types
-- Maruti Swift (1): Petrol, CNG
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 1, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 1, 'CNG', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Maruti Baleno (2): Petrol, CNG
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 2, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 2, 'CNG', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Maruti Wagon R (3): Petrol, CNG
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 3, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 3, 'CNG', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Maruti Vitara Brezza (4): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 4, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Maruti Ertiga (5): Petrol, CNG
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 5, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 5, 'CNG', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Maruti Ciaz (6): Petrol, CNG
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 6, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 6, 'CNG', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;

-- Maruti Alto 800 (7): Petrol, CNG
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 7, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 7, 'CNG', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;

-- Maruti Ignis (8): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 8, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Hyundai Creta (9): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 9, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 9, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Hyundai i20 (10): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 10, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 10, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;

-- Hyundai Verna (11): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 11, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 11, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;

-- Hyundai Venue (12): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 12, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 12, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;

-- Hyundai Tucson (13): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 13, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 13, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Hyundai Aura (14): Petrol, CNG
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 14, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 14, 'CNG', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Hyundai Grand i10 (15): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 15, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Tata Nexon (16): Petrol, Diesel, Electric
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 16, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 16, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 16, 'Electric', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;

-- Tata Harrier (17): Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 17, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 17, 'Petrol', y FROM (SELECT 2023 y UNION SELECT 2024) years;

-- Tata Punch (18): Petrol, Electric
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 18, 'Petrol', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 18, 'Electric', y FROM (SELECT 2023 y UNION SELECT 2024) years;

-- Tata Tiago (19): Petrol, Electric, CNG
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 19, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 19, 'Electric', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 19, 'CNG', y FROM (SELECT 2023 y UNION SELECT 2024) years;

-- Tata Altroz (20): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 20, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 20, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;

-- Tata Safari (21): Diesel, Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 21, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 21, 'Petrol', y FROM (SELECT 2023 y UNION SELECT 2024) years;

-- Mahindra Scorpio N (22): Diesel, Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 22, 'Diesel', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 22, 'Petrol', y FROM (SELECT 2023 y UNION SELECT 2024) years;

-- Mahindra XUV700 (23): Diesel, Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 23, 'Diesel', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 23, 'Petrol', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Mahindra Thar (24): Diesel, Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 24, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 24, 'Petrol', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Mahindra Bolero (25): Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 25, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Mahindra XUV300 (26): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 26, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 26, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Mahindra Marazzo (27): Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 27, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;

-- Honda City (28): Petrol, Diesel, Hybrid
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 28, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 28, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 28, 'Hybrid', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;

-- Honda Amaze (29): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 29, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 29, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;

-- Honda WR-V (30): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 30, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 30, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;

-- Toyota Fortuner (31): Diesel, Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 31, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 31, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Toyota Innova Crysta (32): Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 32, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;

-- Toyota Urban Cruiser Hyryder (33): Petrol, Hybrid
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 33, 'Petrol', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 33, 'Hybrid', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;

-- Toyota Glanza (34): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 34, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Toyota Camry (35): Hybrid
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 35, 'Hybrid', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Ford EcoSport (36): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 36, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 36, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;

-- Ford Endeavour (37): Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 37, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;

-- Ford Figo (38): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 38, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 38, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021) years;

-- VW Taigun (39): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 39, 'Petrol', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- VW Virtus (40): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 40, 'Petrol', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;

-- VW Polo (41): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 41, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 41, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;

-- VW Tiguan (42): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 42, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Nissan Magnite (43): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 43, 'Petrol', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Nissan Kicks (44): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 44, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 44, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;

-- Nissan Sunny (45): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 45, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 45, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022) years;

-- Renault Kiger (46): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 46, 'Petrol', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Renault Kwid (47): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 47, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Renault Triber (48): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 48, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Kia Seltos (49): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 49, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 49, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Kia Sonet (50): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 50, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 50, 'Diesel', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Kia Carens (51): Petrol, Diesel
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 51, 'Petrol', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 51, 'Diesel', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;

-- Kia EV6 (52): Electric
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 52, 'Electric', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;

-- Škoda Kushaq (53): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 53, 'Petrol', y FROM (SELECT 2021 y UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Škoda Slavia (54): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 54, 'Petrol', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;

-- Škoda Superb (55): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 55, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Škoda Octavia (56): Petrol
INSERT INTO car_variants (model_id, fuel_type, year)
SELECT 56, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;

-- =============================================================================
-- COMMON PROBLEMS (seed for popular car variants)
-- =============================================================================

-- Maruti Swift Petrol (variants 1-5)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Clutch Plate Wear', 'Clutch becomes hard or slips while changing gears. Common in city driving conditions.', 'high', 4500.00
FROM car_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'AC Compressor Noise', 'Loud noise from AC compressor when AC is turned on. Cooling may be reduced.', 'medium', 8500.00
FROM car_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Engine Mounting Issue', 'Excessive vibration at idle due to worn engine mounts.', 'medium', 3200.00
FROM car_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Fuel Pump Failure', 'Car struggles to accelerate or shuts off. Fuel pump needs replacement.', 'high', 6500.00
FROM car_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Power Window Motor', 'Power windows move slowly or stop working.', 'low', 2800.00
FROM car_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

-- Hyundai Creta Petrol (variants 41-45)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Diesel Particulate Filter Clogging', 'DPF filter clogged causing reduced power and warning light.', 'high', 15000.00
FROM car_variants v WHERE v.model_id = 9 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Infotainment System Freeze', 'Touch screen freezes or restarts randomly.', 'medium', 12000.00
FROM car_variants v WHERE v.model_id = 9 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Sunroof Jamming', 'Sunroof gets stuck while opening or closing.', 'medium', 4500.00
FROM car_variants v WHERE v.model_id = 9 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Brake Pad Wear', 'Squeaking sound from brakes. Reduced braking performance.', 'high', 3500.00
FROM car_variants v WHERE v.model_id = 9 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Steering Rack Issue', 'Knocking sound when turning steering wheel.', 'high', 18000.00
FROM car_variants v WHERE v.model_id = 9 AND v.fuel_type = 'Diesel';

-- Tata Nexon Petrol (variants 81-85)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Turbocharger Issue', 'Whistling sound from turbo. Loss of power during acceleration.', 'high', 22000.00
FROM car_variants v WHERE v.model_id = 16 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Infotainment Glitch', 'Touchscreen responsiveness issues or random reboots.', 'medium', 8000.00
FROM car_variants v WHERE v.model_id = 16 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Suspension Noise', 'Thud sound from rear suspension on potholes.', 'medium', 4500.00
FROM car_variants v WHERE v.model_id = 16 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Battery Drain (EV)', 'Range lower than expected. Battery health degradation.', 'high', 35000.00
FROM car_variants v WHERE v.model_id = 16 AND v.fuel_type = 'Electric';

-- Toyota Fortuner Diesel (variants 151-155)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Transmission Fluid Leak', 'Automatic transmission fluid leaking from seals.', 'high', 12000.00
FROM car_variants v WHERE v.model_id = 31 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Brake Caliper Sticking', 'Brake caliper piston stuck causing pulling to one side.', 'high', 7500.00
FROM car_variants v WHERE v.model_id = 31 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Coolant Leak', 'Engine coolant leaking from radiator or hose connections.', 'high', 3500.00
FROM car_variants v WHERE v.model_id = 31 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Alternator Failure', 'Battery warning light on. Alternator not charging battery.', 'medium', 8500.00
FROM car_variants v WHERE v.model_id = 31 AND v.fuel_type = 'Petrol';

-- Honda City Petrol (variants 136-140)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Idling Issue', 'Engine RPM fluctuates at idle. May stall at traffic stops.', 'high', 4000.00
FROM car_variants v WHERE v.model_id = 28 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'AC Not Cooling', 'AC blows warm air. Refrigerant leak or compressor issue.', 'high', 6000.00
FROM car_variants v WHERE v.model_id = 28 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'CVT Transmission Jerk', 'CVT gearbox jerks during acceleration or deceleration.', 'medium', 9500.00
FROM car_variants v WHERE v.model_id = 28 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Rear Shock Absorber Leak', 'Oil leaking from rear shock absorbers.', 'medium', 5000.00
FROM car_variants v WHERE v.model_id = 28 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Hybrid Battery Health', 'Hybrid battery efficiency reduced. Lower fuel economy.', 'high', 45000.00
FROM car_variants v WHERE v.model_id = 28 AND v.fuel_type = 'Hybrid';

-- Mahindra XUV700 Diesel (variants 116-119)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'AdBlue System Issue', 'AdBlue warning light. System requires service or refill.', 'high', 8000.00
FROM car_variants v WHERE v.model_id = 23 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Sunroof Rattle', 'Sunroof makes rattling noise on rough roads.', 'low', 3000.00
FROM car_variants v WHERE v.model_id = 23 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, '360 Camera Calibration', '360-degree camera view misaligned or distorted.', 'medium', 2500.00
FROM car_variants v WHERE v.model_id = 23 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'TPMS Sensor Fault', 'Tyre pressure monitoring system shows false warnings.', 'low', 3500.00
FROM car_variants v WHERE v.model_id = 23 AND v.fuel_type = 'Petrol';

-- Kia Seltos Petrol (variants 241-245)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Engine Oil Consumption', 'Engine consumes more oil than normal between services.', 'high', 3000.00
FROM car_variants v WHERE v.model_id = 49 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Dual Clutch Transmission Issue', 'Jerky shifts or shuddering from DCT gearbox.', 'high', 15000.00
FROM car_variants v WHERE v.model_id = 49 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Keyless Entry Not Working', 'Smart key not detected. Door does not unlock.', 'medium', 2500.00
FROM car_variants v WHERE v.model_id = 49 AND v.fuel_type = 'Petrol';

-- Mahindra Thar Diesel (variants 126-130)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Soft Top Leak', 'Water leaking through soft top during rain.', 'medium', 2000.00
FROM car_variants v WHERE v.model_id = 24 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Gearbox Notchiness', 'Gears are hard to engage, especially 1st and 2nd.', 'medium', 3500.00
FROM car_variants v WHERE v.model_id = 24 AND v.fuel_type = 'Diesel';

-- Tata Harrier Diesel (variants 91-95)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Tailgate Misalignment', 'Tailgate does not close flush with body panels.', 'medium', 2000.00
FROM car_variants v WHERE v.model_id = 17 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Defogger Not Working', 'Rear windshield defogger fails to clear fog.', 'low', 1800.00
FROM car_variants v WHERE v.model_id = 17 AND v.fuel_type = 'Diesel';

-- Honda Elevate (not in variants yet, but let's add for all its variants if we had any)
-- Actually model 31 (Elevate) doesn't have variants seeded. Skip.

-- Toyota Innova Crysta Diesel (variants 156-159)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'AC Blower Motor Failure', 'AC fan stops working on certain speed settings.', 'medium', 5500.00
FROM car_variants v WHERE v.model_id = 32 AND v.fuel_type = 'Diesel';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Door Lock Actuator', 'Central locking does not work on one or more doors.', 'low', 2500.00
FROM car_variants v WHERE v.model_id = 32 AND v.fuel_type = 'Diesel';

-- VW Taigun Petrol (variants 181-184)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'DSG Gearbox Jerk', 'DSG automatic transmission jerks at low speeds.', 'high', 18000.00
FROM car_variants v WHERE v.model_id = 39 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Wireless Charger Overheating', 'Phone charger pad overheats and stops charging.', 'low', 1500.00
FROM car_variants v WHERE v.model_id = 39 AND v.fuel_type = 'Petrol';

-- Ford EcoSport Petrol (variants 171-173)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Timing Chain Noise', 'Rattling noise from timing chain area. Needs replacement.', 'high', 8500.00
FROM car_variants v WHERE v.model_id = 36 AND v.fuel_type = 'Petrol';

-- Škoda Kushaq Petrol (variants 261-264)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'AC Evaporator Leak', 'AC cooling reduces gradually. Refrigerant leak in cabin.', 'high', 12000.00
FROM car_variants v WHERE v.model_id = 53 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Rear Wiper Motor', 'Rear wiper stops working or moves slowly.', 'low', 2200.00
FROM car_variants v WHERE v.model_id = 53 AND v.fuel_type = 'Petrol';

-- Renault Kwid Petrol (variants 236-240)
INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Engine Overheating', 'Temperature gauge rises quickly in traffic.', 'high', 5500.00
FROM car_variants v WHERE v.model_id = 47 AND v.fuel_type = 'Petrol';

INSERT INTO car_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Wheel Bearing Noise', 'Humming noise from wheels that increases with speed.', 'medium', 2500.00
FROM car_variants v WHERE v.model_id = 47 AND v.fuel_type = 'Petrol';
