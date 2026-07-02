-- =============================================================================
-- V2: Add Bike Module (Companies, Models, Variants, Common Problems)
-- =============================================================================

-- 1. Bike Companies
CREATE TABLE bike_companies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    logo_url VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Bike Models
CREATE TABLE bike_models (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_model_company FOREIGN KEY (company_id) REFERENCES bike_companies(id),
    UNIQUE KEY uk_company_model (company_id, slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bike Variants (fuel type + year combinations)
CREATE TABLE bike_variants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    model_id BIGINT NOT NULL,
    fuel_type VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_variant_model FOREIGN KEY (model_id) REFERENCES bike_models(id),
    UNIQUE KEY uk_model_fuel_year (model_id, fuel_type, year)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Bike Common Problems
CREATE TABLE bike_common_problems (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    variant_id BIGINT NOT NULL,
    problem_name VARCHAR(200) NOT NULL,
    description TEXT,
    severity VARCHAR(20) NOT NULL DEFAULT 'medium',
    estimated_cost DECIMAL(10, 2),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_problem_variant FOREIGN KEY (variant_id) REFERENCES bike_variants(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- SEED DATA
-- =============================================================================

-- ---- COMPANIES ----
INSERT INTO bike_companies (name, slug, logo_url) VALUES
('Hero Honda', 'hero-honda', NULL),
('Bajaj', 'bajaj', NULL),
('TVS', 'tvs', NULL),
('Honda', 'honda', NULL),
('Yamaha', 'yamaha', NULL),
('Royal Enfield', 'royal-enfield', NULL),
('Suzuki', 'suzuki', NULL),
('KTM', 'ktm', NULL);

-- ---- MODELS (Hero Honda) ----
INSERT INTO bike_models (company_id, name, slug) VALUES
(1, 'Splendor', 'splendor'),
(1, 'HF Deluxe', 'hf-deluxe'),
(1, 'Passion Pro', 'passion-pro'),
(1, 'Glamour', 'glamour');

-- ---- MODELS (Bajaj) ----
INSERT INTO bike_models (company_id, name, slug) VALUES
(2, 'Pulsar 150', 'pulsar-150'),
(2, 'Pulsar NS200', 'pulsar-ns200'),
(2, 'Platina 110', 'platina-110'),
(2, 'Dominar 400', 'dominar-400'),
(2, 'Avenger Street 220', 'avenger-street-220');

-- ---- MODELS (TVS) ----
INSERT INTO bike_models (company_id, name, slug) VALUES
(3, 'Apache RTR 160', 'apache-rtr-160'),
(3, 'Apache RTR 200', 'apache-rtr-200'),
(3, 'Jupiter', 'jupiter'),
(3, 'Ntorq 125', 'ntorq-125');

-- ---- MODELS (Honda) ----
INSERT INTO bike_models (company_id, name, slug) VALUES
(4, 'Activa 6G', 'activa-6g'),
(4, 'Activa 125', 'activa-125'),
(4, 'CB Shine', 'cb-shine'),
(4, 'CB Hornet 160R', 'cb-hornet-160r'),
(4, 'Unicorn', 'unicorn');

-- ---- MODELS (Yamaha) ----
INSERT INTO bike_models (company_id, name, slug) VALUES
(5, 'MT 15', 'mt-15'),
(5, 'R15 V4', 'r15-v4'),
(5, 'FZ FI V3', 'fz-fi-v3'),
(5, 'Fascino 125', 'fascino-125');

-- ---- MODELS (Royal Enfield) ----
INSERT INTO bike_models (company_id, name, slug) VALUES
(6, 'Classic 350', 'classic-350'),
(6, 'Meteor 350', 'meteor-350'),
(6, 'Hunter 350', 'hunter-350'),
(6, 'Himalayan 450', 'himalayan-450'),
(6, 'Bullet 350', 'bullet-350');

-- ---- MODELS (Suzuki) ----
INSERT INTO bike_models (company_id, name, slug) VALUES
(7, 'Gixxer SF', 'gixxer-sf'),
(7, 'Access 125', 'access-125'),
(7, 'Burgman Street', 'burgman-street'),
(7, 'Intruder 150', 'intruder-150');

-- ---- MODELS (KTM) ----
INSERT INTO bike_models (company_id, name, slug) VALUES
(8, 'Duke 200', 'duke-200'),
(8, 'Duke 250', 'duke-250'),
(8, 'Duke 390', 'duke-390'),
(8, 'RC 200', 'rc-200'),
(8, 'RC 390', 'rc-390');

-- =============================================================================
-- VARIANTS: Generate for each model with fuel types and years
-- =============================================================================

-- Helper: Create variants for a given model_id
-- We'll use INSERT SELECT for each model

-- Model 1: Hero Splendor (commuter, mostly petrol)
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 1, 'Petrol', y FROM (SELECT 2020 AS y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 2: Hero HF Deluxe
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 2, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 2, 'CNG', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023) years;

-- Model 3: Hero Passion Pro
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 3, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 4: Hero Glamour
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 4, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 5: Bajaj Pulsar 150
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 5, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 6: Bajaj Pulsar NS200
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 6, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 7: Bajaj Platina 110
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 7, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 8: Bajaj Dominar 400
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 8, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 9: Bajaj Avenger 220
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 9, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 10: TVS Apache RTR 160
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 10, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 11: TVS Apache RTR 200
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 11, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 12: TVS Jupiter (scooter, petrol)
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 12, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 13: TVS Ntorq 125
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 13, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 14: Honda Activa 6G (scooter)
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 14, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 15: Honda Activa 125
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 15, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 16: Honda CB Shine
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 16, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 17: Honda CB Hornet 160R
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 17, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 18: Honda Unicorn
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 18, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 19: Yamaha MT 15
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 19, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 20: Yamaha R15 V4
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 20, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 21: Yamaha FZ FI V3
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 21, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 22: Yamaha Fascino 125 (scooter)
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 22, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 23: Royal Enfield Classic 350
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 23, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 24: Royal Enfield Meteor 350
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 24, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 25: Royal Enfield Hunter 350
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 25, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 26: Royal Enfield Himalayan 450
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 26, 'Petrol', y FROM (SELECT 2022 y UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 27: Royal Enfield Bullet 350
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 27, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 28: Suzuki Gixxer SF
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 28, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 29: Suzuki Access 125 (scooter)
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 29, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 30: Suzuki Burgman Street
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 30, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 31: Suzuki Intruder 150
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 31, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 32: KTM Duke 200
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 32, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 33: KTM Duke 250
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 33, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 34: KTM Duke 390
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 34, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 35: KTM RC 200
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 35, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- Model 36: KTM RC 390
INSERT INTO bike_variants (model_id, fuel_type, year)
SELECT 36, 'Petrol', y FROM (SELECT 2020 y UNION SELECT 2021 UNION SELECT 2022 UNION SELECT 2023 UNION SELECT 2024) years;

-- =============================================================================
-- COMMON PROBLEMS (seed for select variants)
-- =============================================================================

-- Hero Splendor (variant 1-5, petrol 2020-2024)
INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Engine Starting Issue', 'Bike cranks but does not start. Possible spark plug or carburetor issue.', 'high', 500.00
FROM bike_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Brake Pad Wear', 'Squeaking sound while braking. Reduced braking efficiency.', 'high', 350.00
FROM bike_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Battery Discharge', 'Battery drains quickly or does not hold charge.', 'medium', 1200.00
FROM bike_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Clutch Plate Slippage', 'Engine revs but bike does not accelerate properly.', 'medium', 800.00
FROM bike_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Chain Tension Issue', 'Chain makes noise or feels loose while riding.', 'low', 200.00
FROM bike_variants v WHERE v.model_id = 1 AND v.fuel_type = 'Petrol';

-- Bajaj Pulsar 150 (variant 21-25, petrol)
INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Engine Overheating', 'Engine temperature rises quickly during traffic or long rides.', 'high', 1500.00
FROM bike_variants v WHERE v.model_id = 5 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Front Fork Oil Leak', 'Oil leaks from front suspension forks.', 'high', 600.00
FROM bike_variants v WHERE v.model_id = 5 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Speedometer Not Working', 'Digital speedometer display malfunctions or shows incorrect readings.', 'medium', 1200.00
FROM bike_variants v WHERE v.model_id = 5 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Rear Brake Issue', 'Rear brake feels spongy or does not engage properly.', 'high', 450.00
FROM bike_variants v WHERE v.model_id = 5 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Electrical Grip Heaters Not Working', 'Grip heaters on higher variants stop functioning.', 'low', 800.00
FROM bike_variants v WHERE v.model_id = 5 AND v.fuel_type = 'Petrol';

-- Honda Activa 6G (variant 66-70, petrol)
INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Kick Start Not Working', 'Kick start lever jams or does not engage.', 'medium', 300.00
FROM bike_variants v WHERE v.model_id = 14 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Variator Roller Wear', 'Scooter vibrates during acceleration. Worn variator rollers.', 'medium', 600.00
FROM bike_variants v WHERE v.model_id = 14 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Self Start Not Working', 'Starter motor does not engage or makes clicking sound.', 'high', 900.00
FROM bike_variants v WHERE v.model_id = 14 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Brake Shoe Replacement', 'Brakes are not effective. Scrapping sound from drum.', 'high', 250.00
FROM bike_variants v WHERE v.model_id = 14 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Tubeless Tyre Puncture', 'Slow air leak from tubeless tyre. Needs plugging.', 'low', 150.00
FROM bike_variants v WHERE v.model_id = 14 AND v.fuel_type = 'Petrol';

-- Yamaha R15 V4 (variant 96-100, petrol)
INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Engine Knocking Sound', 'Abnormal knocking or pinging sound from engine.', 'high', 3000.00
FROM bike_variants v WHERE v.model_id = 20 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Coolant Leak', 'Green coolant puddle under bike after parking.', 'high', 500.00
FROM bike_variants v WHERE v.model_id = 20 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Clutch Wire Breakage', 'Clutch lever feels loose or clutch does not disengage.', 'medium', 350.00
FROM bike_variants v WHERE v.model_id = 20 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Headlight Bulb Replacement', 'Low beam or high beam not working.', 'low', 850.00
FROM bike_variants v WHERE v.model_id = 20 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Rear Tyre Wear', 'Rear tyre worn out due to aggressive riding or misalignment.', 'high', 4200.00
FROM bike_variants v WHERE v.model_id = 20 AND v.fuel_type = 'Petrol';

-- Royal Enfield Classic 350 (variant 111-115, petrol)
INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Vibrations at High Speed', 'Excessive handlebar and footpeg vibration above 80 km/h.', 'medium', 1000.00
FROM bike_variants v WHERE v.model_id = 23 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Oil Leak from Engine', 'Engine oil leaking from gaskets or drain plug.', 'high', 700.00
FROM bike_variants v WHERE v.model_id = 23 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Headlight Dim', 'Headlight output is weak or flickering.', 'medium', 600.00
FROM bike_variants v WHERE v.model_id = 23 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Brake Fluid Change', 'Brake fluid needs replacement for optimal braking.', 'high', 400.00
FROM bike_variants v WHERE v.model_id = 23 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Silencer Rust', 'Exhaust silencer showing signs of rust and corrosion.', 'low', 2500.00
FROM bike_variants v WHERE v.model_id = 23 AND v.fuel_type = 'Petrol';

-- KTM Duke 390 (variant 166-170, petrol)
INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Radiator Fan Not Working', 'Engine temperature rises but radiator fan does not spin.', 'high', 2800.00
FROM bike_variants v WHERE v.model_id = 34 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'ABS Warning Light', 'ABS warning light stays on after riding.', 'high', 1500.00
FROM bike_variants v WHERE v.model_id = 34 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Chain Sprocket Replacement', 'Chain worn out. Makes noise and needs replacement.', 'high', 2500.00
FROM bike_variants v WHERE v.model_id = 34 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Fuel Pump Issue', 'Bike struggles to accelerate or shuts off while riding.', 'high', 4500.00
FROM bike_variants v WHERE v.model_id = 34 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'TFT Display Glitch', 'TFT instrument cluster freezes or shows garbled data.', 'medium', 3500.00
FROM bike_variants v WHERE v.model_id = 34 AND v.fuel_type = 'Petrol';

-- TVS Apache RTR 160 (variant 46-50, petrol)
INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Racing Stripes Fading', 'Graphics and racing stripes are peeling off.', 'low', 600.00
FROM bike_variants v WHERE v.model_id = 10 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Rear Shock Absorber Issue', 'Rear suspension feels stiff or leaking oil.', 'medium', 1800.00
FROM bike_variants v WHERE v.model_id = 10 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Digital Meter Problem', 'Digital meter shows erratic readings or blank screen.', 'medium', 2200.00
FROM bike_variants v WHERE v.model_id = 10 AND v.fuel_type = 'Petrol';

-- Bajaj Dominar 400 (variant 36-40, petrol)
INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Engine Warning Light', 'Check engine light stays illuminated.', 'high', 1200.00
FROM bike_variants v WHERE v.model_id = 8 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Side Stand Sensor Issue', 'Engine cuts off even when side stand is up.', 'medium', 400.00
FROM bike_variants v WHERE v.model_id = 8 AND v.fuel_type = 'Petrol';

INSERT INTO bike_common_problems (variant_id, problem_name, description, severity, estimated_cost)
SELECT v.id, 'Windshield Cracking', 'Front windshield developing cracks.', 'low', 1800.00
FROM bike_variants v WHERE v.model_id = 8 AND v.fuel_type = 'Petrol';
