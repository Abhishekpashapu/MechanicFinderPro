-- =============================================================================
-- V8: Add payments table
-- =============================================================================

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    mechanic_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(10) NOT NULL COMMENT 'UPI, CARD, CASH',
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING, COMPLETED, FAILED, REFUNDED',
    transaction_id VARCHAR(100) UNIQUE DEFAULT NULL,
    upi_id VARCHAR(100) DEFAULT NULL,
    upi_transaction_ref VARCHAR(50) DEFAULT NULL,
    card_last_four VARCHAR(4) DEFAULT NULL,
    card_holder_name VARCHAR(100) DEFAULT NULL,
    card_type VARCHAR(20) DEFAULT NULL COMMENT 'CREDIT, DEBIT',
    receipt_number VARCHAR(30) UNIQUE DEFAULT NULL,
    invoice_url VARCHAR(500) DEFAULT NULL,
    notes VARCHAR(200) DEFAULT NULL,
    paid_at DATETIME DEFAULT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_pay_booking FOREIGN KEY (booking_id) REFERENCES bookings(id),
    CONSTRAINT fk_pay_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_pay_mechanic FOREIGN KEY (mechanic_id) REFERENCES mechanics(id),
    INDEX idx_pay_booking (booking_id),
    INDEX idx_pay_user (user_id),
    INDEX idx_pay_mechanic (mechanic_id),
    INDEX idx_pay_status (payment_status),
    INDEX idx_pay_transaction (transaction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
