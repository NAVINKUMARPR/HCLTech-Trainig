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

CREATE TABLE app_user (
    user_id    BIGSERIAL PRIMARY KEY,
    full_name  VARCHAR(120) NOT NULL,
    username   VARCHAR(80)  NOT NULL UNIQUE,
    password   VARCHAR(120) NOT NULL,
    role       VARCHAR(40)  NOT NULL DEFAULT 'SUPERVISOR',
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE product (
    product_id      BIGSERIAL PRIMARY KEY,
    product_code    VARCHAR(40)  NOT NULL UNIQUE,
    product_name    VARCHAR(150) NOT NULL,
    unit_of_measure VARCHAR(30)  NOT NULL DEFAULT 'UNITS',
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE customer_order (
    customer_order_id  BIGSERIAL PRIMARY KEY,
    customer_reference VARCHAR(100) NOT NULL,
    product_id         BIGINT       NOT NULL,
    ordered_quantity   INT          NOT NULL,
    order_date         DATE         NOT NULL,
    due_date           DATE         NOT NULL,
    status             VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES product(product_id)
);

CREATE TABLE production_order (
    production_order_id       BIGSERIAL PRIMARY KEY,
    customer_order_id         BIGINT      NOT NULL,
    product_id                BIGINT      NOT NULL,
    planned_quantity          INT         NOT NULL,
    approved_overrun_quantity INT         NOT NULL DEFAULT 0,
    priority                  INT         NOT NULL DEFAULT 5,
    planned_start             DATE        NOT NULL,
    planned_end               DATE        NOT NULL,
    status                    VARCHAR(30) NOT NULL DEFAULT 'PLANNED',
    created_at                TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_order_id) REFERENCES customer_order(customer_order_id),
    FOREIGN KEY (product_id) REFERENCES product(product_id)
);

CREATE TABLE machine (
    machine_id     BIGSERIAL PRIMARY KEY,
    machine_code   VARCHAR(40)    NOT NULL UNIQUE,
    machine_name   VARCHAR(120)   NOT NULL,
    status         VARCHAR(30)    NOT NULL DEFAULT 'ACTIVE',
    rated_capacity DECIMAL(10, 2) NOT NULL,
    created_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE shift (
    shift_id   BIGSERIAL PRIMARY KEY,
    shift_name VARCHAR(60) NOT NULL UNIQUE,
    start_time TIME        NOT NULL,
    end_time   TIME        NOT NULL
);

CREATE TABLE allocation (
    allocation_id       BIGSERIAL PRIMARY KEY,
    production_order_id BIGINT      NOT NULL,
    machine_id          BIGINT      NOT NULL,
    shift_id            BIGINT      NOT NULL,
    planned_start       TIMESTAMP   NOT NULL,
    planned_end         TIMESTAMP   NOT NULL,
    status              VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    FOREIGN KEY (production_order_id) REFERENCES production_order(production_order_id) ON DELETE CASCADE,
    FOREIGN KEY (machine_id) REFERENCES machine(machine_id),
    FOREIGN KEY (shift_id) REFERENCES shift(shift_id)
);

CREATE TABLE production_entry (
    production_entry_id       BIGSERIAL PRIMARY KEY,
    production_order_id       BIGINT    NOT NULL,
    machine_id                BIGINT    NOT NULL,
    shift_id                  BIGINT    NOT NULL,
    supervisor_id             BIGINT    NOT NULL,
    production_date           DATE      NOT NULL,
    produced_quantity         INT       NOT NULL,
    approved_overrun_quantity INT       NOT NULL DEFAULT 0,
    locked                    BOOLEAN   NOT NULL DEFAULT FALSE,
    shift_closed_at           TIMESTAMP NULL,
    created_at                TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (production_order_id) REFERENCES production_order(production_order_id),
    FOREIGN KEY (machine_id) REFERENCES machine(machine_id),
    FOREIGN KEY (shift_id) REFERENCES shift(shift_id),
    FOREIGN KEY (supervisor_id) REFERENCES app_user(user_id)
);

CREATE TABLE material (
    material_id     BIGSERIAL PRIMARY KEY,
    material_code   VARCHAR(40)  NOT NULL UNIQUE,
    material_name   VARCHAR(120) NOT NULL,
    unit_of_measure VARCHAR(30)  NOT NULL DEFAULT 'KG'
);

CREATE TABLE material_consumption (
    consumption_id      BIGSERIAL PRIMARY KEY,
    production_entry_id BIGINT         NOT NULL,
    material_id         BIGINT         NOT NULL,
    consumed_quantity   DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (production_entry_id) REFERENCES production_entry(production_entry_id) ON DELETE CASCADE,
    FOREIGN KEY (material_id) REFERENCES material(material_id)
);

CREATE TABLE inspection (
    inspection_id       BIGSERIAL PRIMARY KEY,
    production_entry_id BIGINT       NOT NULL,
    inspector_id        BIGINT       NOT NULL,
    inspected_quantity  INT          NOT NULL,
    accepted_quantity   INT          NOT NULL,
    rejected_quantity   INT          NOT NULL,
    rejection_reason    VARCHAR(255) NULL,
    inspected_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (production_entry_id) REFERENCES production_entry(production_entry_id) ON DELETE CASCADE,
    FOREIGN KEY (inspector_id) REFERENCES app_user(user_id)
);

CREATE TABLE dispatch (
    dispatch_id          BIGSERIAL PRIMARY KEY,
    customer_order_id    BIGINT       NOT NULL,
    created_by           BIGINT       NOT NULL,
    delivery_note_number VARCHAR(60)  NOT NULL UNIQUE,
    dispatch_date        DATE         NOT NULL,
    dispatched_quantity  INT          NOT NULL,
    carrier_reference    VARCHAR(100) NULL,
    created_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_order_id) REFERENCES customer_order(customer_order_id),
    FOREIGN KEY (created_by) REFERENCES app_user(user_id)
);

CREATE TABLE audit_log (
    audit_id      BIGSERIAL PRIMARY KEY,
    entity_name   VARCHAR(80) NOT NULL,
    entity_id     BIGINT      NOT NULL,
    action        VARCHAR(40) NOT NULL,
    actor_user_id BIGINT      NOT NULL,
    details       TEXT        NULL,
    occurred_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);
