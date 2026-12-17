INSERT INTO app_user (full_name, username, password, role, active) VALUES
('Aarav Admin',      'admin',      'admin123',      'ADMIN',              TRUE),
('Priya Planner',    'planner',    'planner123',    'PRODUCTION_PLANNER', TRUE),
('Suresh Supervisor','supervisor', 'supervisor123', 'SUPERVISOR',         TRUE),
('Kavya Inspector',  'inspector',  'inspector123',  'QUALITY_INSPECTOR',  TRUE);

INSERT INTO product (product_code, product_name, unit_of_measure, active) VALUES
('PROD-101', 'Gear Housing A', 'UNITS', TRUE),
('PROD-102', 'Drive Shaft B',  'UNITS', TRUE);

INSERT INTO machine (machine_code, machine_name, status, rated_capacity) VALUES
('CNC-01', 'CNC Milling Center 01', 'ACTIVE', 120.00),
('CNC-02', 'CNC Turning Lathe 02',  'ACTIVE', 100.00);

INSERT INTO shift (shift_name, start_time, end_time) VALUES
('Morning Shift',   '06:00:00', '14:00:00'),
('Afternoon Shift', '14:00:00', '22:00:00');

INSERT INTO material (material_code, material_name, unit_of_measure) VALUES
('MAT-AL6061', 'Aluminum Alloy 6061', 'KG');
