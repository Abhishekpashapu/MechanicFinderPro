-- =============================================================================
-- V5: Add review enhancement fields (reply, report, images)
-- =============================================================================

ALTER TABLE reviews
    ADD COLUMN image_urls VARCHAR(2000) DEFAULT NULL COMMENT 'Comma-separated image URLs',
    ADD COLUMN reply VARCHAR(2000) DEFAULT NULL,
    ADD COLUMN reply_date DATETIME DEFAULT NULL,
    ADD COLUMN reported TINYINT(1) NOT NULL DEFAULT 0,
    ADD COLUMN report_reason VARCHAR(500) DEFAULT NULL,
    ADD COLUMN reported_by_id BIGINT DEFAULT NULL,
    ADD COLUMN updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ADD INDEX idx_review_reported (reported),
    ADD CONSTRAINT fk_review_reported_by FOREIGN KEY (reported_by_id) REFERENCES users(id);
