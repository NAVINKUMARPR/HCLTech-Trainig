-- =============================================================================
-- Manuflow Database Schema (PostgreSQL 16)
-- Run against database `manuflow_db`:
--   psql -U postgres -d manuflow_db -f sql/01_schema.sql
-- =============================================================================

DROP VIEW IF EXISTS vw_machine_production_summary;
DROP VIEW IF EXISTS vw_order_progress;

DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS dispatch;
DROP TABLE IF EXISTS inspection;
DROP TABLE IF EXISTS material_consumption;
DROP TABLE IF EXISTS material;
DROP TABLE IF EXISTS production_entry;
DROP TABLE IF EXISTS allocation;
DROP TABLE IF EXISTS shift;
DROP TABLE IF EXISTS machine;
DROP TABLE IF EXISTS production_order;
DROP TABLE IF EXISTS customer_order;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS app_user;

-- 1. Users
CREATE TABLE app_user (
    user_id    BIGSERIAL PRIMARY KEY,
    full_name  VARCHAR(120) NOT NULL,
    username   VARCHAR(80)  NOT NULL UNIQUE,
    password   VARCHAR(120) NOT NULL,
    role       VARCHAR(40)  NOT NULL DEFAULT 'SUPERVISOR',
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_user_role CHECK (
        role IN ('ADMIN', 'PRODUCTION_PLANNER', 'SUPERVISOR', 'QUALITY_INSPECTOR')
    )
);

-- 2. Products
CREATE TABLE product (
    product_id      BIGSERIAL PRIMARY KEY,
    product_code    VARCHAR(40)  NOT NULL UNIQUE,
    product_name    VARCHAR(150) NOT NULL,
    unit_of_measure VARCHAR(30)  NOT NULL DEFAULT 'UNITS',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Customer Orders
CREATE TABLE customer_order (
    customer_order_id  BIGSERIAL PRIMARY KEY,
    customer_reference VARCHAR(100) NOT NULL,
    product_id         BIGINT       NOT NULL REFERENCES product(product_id),
    ordered_quantity   INT          NOT NULL,
    order_date         DATE         NOT NULL,
    due_date           DATE         NOT NULL,
    status             VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_customer_order_qty CHECK (ordered_quantity > 0),
    CONSTRAINT chk_customer_order_dates CHECK (due_date >= order_date)
);

-- 4. Production Orders
CREATE TABLE production_order (
    production_order_id       BIGSERIAL PRIMARY KEY,
    customer_order_id         BIGINT      NOT NULL REFERENCES customer_order(customer_order_id),
    product_id                BIGINT      NOT NULL REFERENCES product(product_id),
    planned_quantity          INT         NOT NULL,
    approved_overrun_quantity INT         NOT NULL DEFAULT 0,
    priority                  INT         NOT NULL DEFAULT 5,
    planned_start             DATE        NOT NULL,
    planned_end               DATE        NOT NULL,
    status                    VARCHAR(30) NOT NULL DEFAULT 'PLANNED',
    created_at                TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_prod_order_qty CHECK (planned_quantity > 0),
    CONSTRAINT chk_prod_order_overrun CHECK (approved_overrun_quantity >= 0),
    CONSTRAINT chk_prod_order_dates CHECK (planned_end >= planned_start)
);

-- 5. Machines
CREATE TABLE machine (
    machine_id     BIGSERIAL PRIMARY KEY,
    machine_code   VARCHAR(40)    NOT NULL UNIQUE,
    machine_name   VARCHAR(120)   NOT NULL,
    status         VARCHAR(30)    NOT NULL DEFAULT 'ACTIVE',
    rated_capacity DECIMAL(10, 2) NOT NULL,
    created_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_machine_capacity CHECK (rated_capacity > 0)
);

-- 6. Shifts
CREATE TABLE shift (
    shift_id   BIGSERIAL PRIMARY KEY,
    shift_name VARCHAR(60) NOT NULL UNIQUE,
    start_time TIME        NOT NULL,
    end_time   TIME        NOT NULL
);

-- 7. Machine Allocations
CREATE TABLE allocation (
    allocation_id       BIGSERIAL PRIMARY KEY,
    production_order_id BIGINT      NOT NULL REFERENCES production_order(production_order_id) ON DELETE CASCADE,
    machine_id          BIGINT      NOT NULL REFERENCES machine(machine_id),
    shift_id            BIGINT      NOT NULL REFERENCES shift(shift_id),
    planned_start       TIMESTAMP   NOT NULL,
    planned_end         TIMESTAMP   NOT NULL,
    status              VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT chk_alloc_window CHECK (planned_end > planned_start)
);

-- 8. Shift Production Entries
CREATE TABLE production_entry (
    production_entry_id       BIGSERIAL PRIMARY KEY,
    production_order_id       BIGINT    NOT NULL REFERENCES production_order(production_order_id),
    machine_id                BIGINT    NOT NULL REFERENCES machine(machine_id),
    shift_id                  BIGINT    NOT NULL REFERENCES shift(shift_id),
    supervisor_id             BIGINT    NOT NULL REFERENCES app_user(user_id),
    production_date           DATE      NOT NULL,
    produced_quantity         INT       NOT NULL,
    approved_overrun_quantity INT       NOT NULL DEFAULT 0,
    locked                    BOOLEAN   NOT NULL DEFAULT FALSE,
    shift_closed_at           TIMESTAMP NULL,
    created_at                TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_entry_produced CHECK (produced_quantity >= 0),
    CONSTRAINT chk_entry_overrun CHECK (approved_overrun_quantity >= 0)
);

-- 9. Raw Materials
CREATE TABLE material (
    material_id     BIGSERIAL PRIMARY KEY,
    material_code   VARCHAR(40)  NOT NULL UNIQUE,
    material_name   VARCHAR(120) NOT NULL,
    unit_of_measure VARCHAR(30)  NOT NULL DEFAULT 'KG'
);

-- 10. Material Consumption (ON DELETE CASCADE when entry is removed)
CREATE TABLE material_consumption (
    consumption_id      BIGSERIAL PRIMARY KEY,
    production_entry_id BIGINT         NOT NULL REFERENCES production_entry(production_entry_id) ON DELETE CASCADE,
    material_id         BIGINT         NOT NULL REFERENCES material(material_id),
    consumed_quantity   DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_consumed_qty CHECK (consumed_quantity > 0)
);

-- 11. Quality Inspections (ON DELETE CASCADE when entry is removed)
CREATE TABLE inspection (
    inspection_id       BIGSERIAL PRIMARY KEY,
    production_entry_id BIGINT       NOT NULL REFERENCES production_entry(production_entry_id) ON DELETE CASCADE,
    inspector_id        BIGINT       NOT NULL REFERENCES app_user(user_id),
    inspected_quantity  INT          NOT NULL,
    accepted_quantity   INT          NOT NULL,
    rejected_quantity   INT          NOT NULL,
    rejection_reason    VARCHAR(255) NULL,
    inspected_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_inspected_positive CHECK (inspected_quantity > 0),
    CONSTRAINT chk_inspection_non_negative CHECK (accepted_quantity >= 0 AND rejected_quantity >= 0),
    CONSTRAINT chk_inspection_reconcile CHECK (accepted_quantity + rejected_quantity = inspected_quantity)
);

-- 12. Dispatches
CREATE TABLE dispatch (
    dispatch_id          BIGSERIAL PRIMARY KEY,
    customer_order_id    BIGINT       NOT NULL REFERENCES customer_order(customer_order_id),
    created_by           BIGINT       NOT NULL REFERENCES app_user(user_id),
    delivery_note_number VARCHAR(60)  NOT NULL UNIQUE,
    dispatch_date        DATE         NOT NULL,
    dispatched_quantity  INT          NOT NULL,
    carrier_reference    VARCHAR(100) NULL,
    created_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_dispatch_qty CHECK (dispatched_quantity > 0)
);

-- 13. Audit Log
CREATE TABLE audit_log (
    audit_id      BIGSERIAL PRIMARY KEY,
    entity_name   VARCHAR(80) NOT NULL,
    entity_id     BIGINT      NOT NULL,
    action        VARCHAR(40) NOT NULL,
    actor_user_id BIGINT      NOT NULL,
    details       TEXT        NULL,
    occurred_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =============================================================================
-- Composite Indexes (Day 22)
-- =============================================================================
CREATE INDEX idx_order_status_due ON customer_order (status, due_date);
CREATE INDEX idx_alloc_machine_window ON allocation (machine_id, planned_start, planned_end);
CREATE INDEX idx_entry_date_machine ON production_entry (production_date, machine_id);
CREATE INDEX idx_audit_entity ON audit_log (entity_name, entity_id);

-- =============================================================================
-- Reporting Views (Day 22)
-- =============================================================================
CREATE OR REPLACE VIEW vw_order_progress AS
SELECT co.customer_order_id,
       co.customer_reference,
       p.product_code,
       p.product_name,
       co.ordered_quantity,
       co.due_date,
       co.status,
       COALESCE(SUM(pe.produced_quantity), 0) AS total_produced,
       COALESCE(SUM(i.accepted_quantity), 0)  AS total_accepted,
       COALESCE(SUM(i.rejected_quantity), 0)  AS total_rejected
FROM customer_order co
INNER JOIN product p ON co.product_id = p.product_id
LEFT JOIN production_order po ON co.customer_order_id = po.customer_order_id
LEFT JOIN production_entry pe ON po.production_order_id = pe.production_order_id
LEFT JOIN inspection i ON pe.production_entry_id = i.production_entry_id
GROUP BY co.customer_order_id, co.customer_reference, p.product_code, p.product_name,
         co.ordered_quantity, co.due_date, co.status;

CREATE OR REPLACE VIEW vw_machine_production_summary AS
SELECT m.machine_id,
       m.machine_code,
       m.machine_name,
       m.status AS machine_status,
       m.rated_capacity,
       COUNT(DISTINCT pe.production_entry_id) AS total_entries,
       COALESCE(SUM(pe.produced_quantity), 0) AS total_produced_quantity
FROM machine m
LEFT JOIN production_entry pe ON m.machine_id = pe.machine_id
GROUP BY m.machine_id, m.machine_code, m.machine_name, m.status, m.rated_capacity;
