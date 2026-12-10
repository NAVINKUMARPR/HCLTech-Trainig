-- ==========================================================
-- 02_data.sql : Sample Data
-- 12 Students, 5 Courses, 16 Enrollments, 15 Payments
-- ==========================================================

-- 12 Student records (Students 11 & 12 have no enrollments)
INSERT INTO student (student_id, student_name, department, email, admission_date) VALUES
(1,  'Arun Kumar',    'CSE',  'arun@college.edu',    '2024-07-01'),
(2,  'Bala Murugan',  'IT',   'bala@college.edu',    '2024-07-02'),
(3,  'Charan Raj',    'ECE',  'charan@college.edu',  '2024-07-03'),
(4,  'Deepak Sharma', 'CSE',  'deepak@college.edu',  '2024-07-04'),
(5,  'Ezhil Nathan',  'IT',   'ezhil@college.edu',   '2024-07-05'),
(6,  'Gokul Krishnan','MECH', 'gokul@college.edu',   '2024-07-06'),
(7,  'Hari Prasad',   'ECE',  'hari@college.edu',    '2024-07-07'),
(8,  'Kiran Patel',   'CSE',  'kiran@college.edu',   '2024-07-08'),
(9,  'Manoj Verma',   'IT',   'manoj@college.edu',   '2024-07-09'),
(10, 'Praveen Nair',  'MECH', 'praveen@college.edu', '2024-07-10'),
(11, 'Surya Prakash', 'CSE',  'surya@college.edu',   '2024-07-11'),
(12, 'Vikram Singh',  'ECE',  'vikram@college.edu',  '2024-07-12');

-- 5 Course records (3 within 5,000 - 20,000; 2 outside range)
INSERT INTO course (course_id, course_name, category, course_fee) VALUES
(101, 'Core Java Programming',       'Programming', 8500.00),
(102, 'Database Systems with SQL',   'Database',    6000.00),
(103, 'Full Stack Web Development',  'Web',        18000.00),
(104, 'Cloud & DevOps Bootcamp',     'Cloud',      24000.00),
(105, 'Git & Linux Essentials',      'Tools',       3500.00);

-- 16 Enrollment records (Course 101 has 5, Course 102 has 4 -> both > 3)
INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
(1001, 1,  101, '2025-01-10', 'COMPLETED'),
(1002, 2,  101, '2025-01-11', 'COMPLETED'),
(1003, 3,  101, '2025-01-12', 'ACTIVE'),
(1004, 4,  101, '2025-01-13', 'ACTIVE'),
(1005, 5,  101, '2025-01-14', 'ACTIVE'),
(1006, 1,  102, '2025-01-15', 'COMPLETED'),
(1007, 2,  102, '2025-01-16', 'ACTIVE'),
(1008, 6,  102, '2025-01-17', 'ACTIVE'),
(1009, 7,  102, '2025-01-18', 'ACTIVE'),
(1010, 1,  103, '2025-01-19', 'ACTIVE'),
(1011, 8,  103, '2025-01-20', 'ACTIVE'),
(1012, 4,  104, '2025-01-21', 'ACTIVE'),
(1013, 3,  103, '2025-01-22', 'ACTIVE'),
(1014, 9,  104, '2025-01-23', 'ACTIVE'),
(1015, 5,  105, '2025-01-24', 'ACTIVE'),
(1016, 10, 105, '2025-01-25', 'ACTIVE');

-- Payment records (1001-1012 SUCCESS, 1013/1015 PENDING, 1014 FAILED, 1016 unpaid)
INSERT INTO payment (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES
(5001, 1001,  8500.00, '2025-01-10', 'SUCCESS'),
(5002, 1002,  8500.00, '2025-01-11', 'SUCCESS'),
(5003, 1003,  8500.00, '2025-01-12', 'SUCCESS'),
(5004, 1004,  8500.00, '2025-01-13', 'SUCCESS'),
(5005, 1005,  8500.00, '2025-01-14', 'SUCCESS'),
(5006, 1006,  6000.00, '2025-01-15', 'SUCCESS'),
(5007, 1007,  6000.00, '2025-01-16', 'SUCCESS'),
(5008, 1008,  6000.00, '2025-01-17', 'SUCCESS'),
(5009, 1009,  6000.00, '2025-01-18', 'SUCCESS'),
(5010, 1010, 18000.00, '2025-01-19', 'SUCCESS'),
(5011, 1011, 18000.00, '2025-01-20', 'SUCCESS'),
(5012, 1012, 24000.00, '2025-01-21', 'SUCCESS'),
(5013, 1013, 18000.00, '2025-01-22', 'PENDING'),
(5014, 1014, 24000.00, '2025-01-23', 'FAILED'),
(5015, 1015,  3500.00, '2025-01-24', 'PENDING');
