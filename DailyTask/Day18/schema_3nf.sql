-- =============================================================================
-- Day 18: College Registrations - Normalized 3NF Relational Schema
-- =============================================================================

-- 1. Students table (depends only on student_id)
CREATE TABLE students (
    student_id    VARCHAR(10)  PRIMARY KEY,
    student_name  VARCHAR(100) NOT NULL,
    student_email VARCHAR(120) NOT NULL UNIQUE,
    department    VARCHAR(50)  NOT NULL
);

-- 2. Faculty table (depends only on faculty_id)
CREATE TABLE faculty (
    faculty_id    VARCHAR(10)  PRIMARY KEY,
    faculty_name  VARCHAR(100) NOT NULL,
    office_room   VARCHAR(30)  NOT NULL
);

-- 3. Courses table (each course is taught by one faculty member)
CREATE TABLE courses (
    course_id     VARCHAR(10)    PRIMARY KEY,
    course_name   VARCHAR(100)   NOT NULL,
    course_fee    DECIMAL(10, 2) NOT NULL CHECK (course_fee >= 0),
    faculty_id    VARCHAR(10)    NOT NULL,
    CONSTRAINT fk_courses_faculty
        FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id)
);

-- 4. Registrations header table (one registration per student per semester)
CREATE TABLE registrations (
    reg_id        VARCHAR(10) PRIMARY KEY,
    student_id    VARCHAR(10) NOT NULL,
    semester      VARCHAR(20) NOT NULL,
    reg_date      DATE        NOT NULL,
    CONSTRAINT fk_registrations_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
);

-- 5. Junction table (resolves many-to-many between registrations and courses)
CREATE TABLE registration_courses (
    reg_id        VARCHAR(10) NOT NULL,
    course_id     VARCHAR(10) NOT NULL,
    PRIMARY KEY (reg_id, course_id),
    CONSTRAINT fk_rc_registration
        FOREIGN KEY (reg_id) REFERENCES registrations(reg_id),
    CONSTRAINT fk_rc_course
        FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

-- 6. Fees table (payment tracking per registration)
CREATE TABLE fees (
    fee_id        VARCHAR(10)    PRIMARY KEY,
    reg_id        VARCHAR(10)    NOT NULL UNIQUE,
    total_amount  DECIMAL(10, 2) NOT NULL CHECK (total_amount >= 0),
    paid_status   VARCHAR(20)    NOT NULL,
    CONSTRAINT fk_fees_registration
        FOREIGN KEY (reg_id) REFERENCES registrations(reg_id)
);

-- =============================================================================
-- Sample Data (Normalized from college_registrations_unnormalized.csv)
-- =============================================================================

INSERT INTO students VALUES
    ('S01', 'Aarav Sharma', 'aarav@college.edu', 'CSE'),
    ('S02', 'Priya Nair',   'priya@college.edu', 'ECE'),
    ('S03', 'Rohan Verma',  'rohan@college.edu', 'MECH');

INSERT INTO faculty VALUES
    ('F01', 'Dr. Rao',     'A-101'),
    ('F02', 'Prof. Meera', 'A-105'),
    ('F03', 'Dr. Kiran',   'B-202'),
    ('F04', 'Prof. Arjun', 'C-110'),
    ('F05', 'Dr. Kavya',   'A-204');

INSERT INTO courses VALUES
    ('CS101', 'Data Structures',      5000.00, 'F01'),
    ('CS102', 'Database Systems',     4500.00, 'F02'),
    ('EC201', 'Digital Electronics',  4800.00, 'F03'),
    ('ME105', 'Thermodynamics',       4200.00, 'F04'),
    ('CS201', 'Operating Systems',    5500.00, 'F02'),
    ('CS202', 'Computer Networks',    5200.00, 'F05');

INSERT INTO registrations VALUES
    ('R101', 'S01', 'Sem-3', '2026-08-01'),
    ('R102', 'S02', 'Sem-3', '2026-08-02'),
    ('R103', 'S03', 'Sem-3', '2026-08-03'),
    ('R104', 'S01', 'Sem-4', '2026-12-01');

INSERT INTO registration_courses VALUES
    ('R101', 'CS101'),
    ('R101', 'CS102'),
    ('R102', 'EC201'),
    ('R102', 'CS101'),
    ('R103', 'ME105'),
    ('R104', 'CS201'),
    ('R104', 'CS202');

INSERT INTO fees VALUES
    ('FEE-101', 'R101',  9500.00, 'Paid'),
    ('FEE-102', 'R102',  9800.00, 'Paid'),
    ('FEE-103', 'R103',  4200.00, 'Pending'),
    ('FEE-104', 'R104', 10700.00, 'Paid');
