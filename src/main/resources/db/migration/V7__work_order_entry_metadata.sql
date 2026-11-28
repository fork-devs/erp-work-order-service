-- =============================================================================
-- V7: Entry metadata on work_orders and branch_id on tasks / task_products
-- =============================================================================

ALTER TABLE work_orders
    ADD COLUMN IF NOT EXISTS appointment_id UUID,
    ADD COLUMN IF NOT EXISTS mileage_in INTEGER,
    ADD COLUMN IF NOT EXISTS entry_inspection_images TEXT;

ALTER TABLE work_order_tasks
    ADD COLUMN IF NOT EXISTS branch_id UUID;

ALTER TABLE work_order_task_products
    ADD COLUMN IF NOT EXISTS branch_id UUID;
