-- =============================================================================
-- V9: Add title, customer_concern, mileage_out, and promised_at to work_orders
-- =============================================================================

ALTER TABLE work_orders
    ADD COLUMN IF NOT EXISTS title VARCHAR(200),
    ADD COLUMN IF NOT EXISTS customer_concern TEXT,
    ADD COLUMN IF NOT EXISTS mileage_out INTEGER,
    ADD COLUMN IF NOT EXISTS promised_at TIMESTAMPTZ;
