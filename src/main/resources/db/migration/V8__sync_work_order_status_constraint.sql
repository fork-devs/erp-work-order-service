-- Synchronize status CHECK constraints in PostgreSQL with WorkOrderStatus enum.
ALTER TABLE work_orders
    DROP CONSTRAINT IF EXISTS ck_work_order_status,
    ADD CONSTRAINT ck_work_order_status CHECK (
        status IN ('RECEIVED', 'IN_DIAGNOSIS', 'QUOTED', 'IN_PROGRESS',
                   'IN_QUALITY_CONTROL', 'READY', 'DELIVERED', 'REJECTED', 'CANCELLED')
    );

ALTER TABLE work_order_status_history
    DROP CONSTRAINT IF EXISTS ck_work_order_history_status,
    ADD CONSTRAINT ck_work_order_history_status CHECK (
        to_status IN ('RECEIVED', 'IN_DIAGNOSIS', 'QUOTED', 'IN_PROGRESS',
                      'IN_QUALITY_CONTROL', 'READY', 'DELIVERED', 'REJECTED', 'CANCELLED')
    );
