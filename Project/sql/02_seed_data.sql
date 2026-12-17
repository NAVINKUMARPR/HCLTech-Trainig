-- =============================================================================
-- Manuflow Sample Seed Data (PostgreSQL 16)
-- =============================================================================

INSERT INTO app_user (full_name, username, password, role, active) VALUES
('Aarav Admin',       'admin',      'admin123',      'ADMIN',              TRUE),
('Priya Planner',     'planner',    'planner123',    'PRODUCTION_PLANNER', TRUE),
('Suresh Supervisor', 'supervisor', 'supervisor123', 'SUPERVISOR',         TRUE),
('Kavya Inspector',   'inspector',  'inspector123',  'QUALITY_INSPECTOR',  TRUE);

INSERT INTO product (product_code, product_name, unit_of_measure, active) VALUES
('PROD-101', 'Gear Housing A', 'UNITS', TRUE),
('PROD-102', 'Drive Shaft B',  'UNITS', TRUE),
('PROD-103', 'Valve Body C',   'UNITS', TRUE);

INSERT INTO machine (machine_code, machine_name, status, rated_capacity) VALUES
('CNC-01',   'CNC Milling Center 01', 'ACTIVE', 120.00),
('CNC-02',   'CNC Turning Lathe 02',  'ACTIVE', 100.00),
('PRESS-01', 'Hydraulic Press 01',    'ACTIVE', 150.00);

INSERT INTO shift (shift_name, start_time, end_time) VALUES
('Morning Shift',   '06:00:00', '14:00:00'),
('Afternoon Shift', '14:00:00', '22:00:00'),
('Night Shift',     '22:00:00', '06:00:00');

INSERT INTO material (material_code, material_name, unit_of_measure) VALUES
('MAT-AL6061', 'Aluminum Alloy 6061', 'KG'),
('MAT-SS304',  'Stainless Steel 304', 'KG');

INSERT INTO customer_order (customer_reference, product_id, ordered_quantity, order_date, due_date, status) VALUES
('CUST-ORD-1001', 1, 100, '2026-12-10', '2026-12-22', 'PLANNED'),
('CUST-ORD-1002', 2,  80, '2026-12-11', '2026-12-24', 'PENDING');

INSERT INTO production_order (customer_order_id, product_id, planned_quantity, approved_overrun_quantity, priority, planned_start, planned_end, status) VALUES
(1, 1, 100, 0, 1, '2026-12-12', '2026-12-20', 'IN_PROGRESS');

INSERT INTO allocation (production_order_id, machine_id, shift_id, planned_start, planned_end, status) VALUES
(1, 1, 1, '2026-12-12 06:00:00', '2026-12-12 14:00:00', 'ACTIVE');

INSERT INTO production_entry (production_order_id, machine_id, shift_id, supervisor_id, production_date, produced_quantity, approved_overrun_quantity, locked, shift_closed_at) VALUES
(1, 1, 1, 3, '2026-12-12', 60, 0, FALSE, CURRENT_TIMESTAMP);

INSERT INTO material_consumption (production_entry_id, material_id, consumed_quantity) VALUES
(1, 1, 45.50);

INSERT INTO inspection (production_entry_id, inspector_id, inspected_quantity, accepted_quantity, rejected_quantity, rejection_reason) VALUES
(1, 4, 60, 58, 2, 'Surface scratch');
