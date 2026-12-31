-- ============================================================================
-- Assignment 5 — SQL and Database
-- Author      : NAVINKUMARPR
-- Database    : test_college_db (MySQL 8.0 / H2 MySQL-mode compatible)
-- Description : Student, Course, and Enrollment schema, seed data,
--               filtering queries (WHERE, IN, BETWEEN, LIKE), joins
--               (INNER JOIN, LEFT JOIN), aggregation report (GROUP BY,
--               HAVING, COUNT, AVG), and transaction demo (COMMIT, ROLLBACK).
-- ============================================================================

CREATE SCHEMA IF NOT EXISTS test_college_db;
USE test_college_db;

-- Clean reset for idempotent execution in the test database
DROP TABLE IF EXISTS enrollment;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS student;

-- ============================================================================
-- 1. TABLE DESIGN (Primary Keys, Foreign Keys, Constraints, and Indexes)
-- ============================================================================

CREATE TABLE student (
    student_id     INT PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL UNIQUE,
    department     VARCHAR(60)  NOT NULL,
    admission_date DATE         NOT NULL,
    gpa            DECIMAL(3, 2) NOT NULL CHECK (gpa >= 0.00 AND gpa <= 10.00)
);

CREATE TABLE course (
    course_id   INT PRIMARY KEY,
    course_code VARCHAR(20)    NOT NULL UNIQUE,
    course_name VARCHAR(100)   NOT NULL,
    department  VARCHAR(60)    NOT NULL,
    credits     INT            NOT NULL CHECK (credits BETWEEN 1 AND 6),
    course_fee  DECIMAL(10, 2) NOT NULL CHECK (course_fee > 0)
);

CREATE TABLE enrollment (
    enrollment_id   INT PRIMARY KEY,
    student_id      INT            NOT NULL,
    course_id       INT            NOT NULL,
    enrollment_date DATE           NOT NULL,
    score           DECIMAL(5, 2)  NULL CHECK (score IS NULL OR (score >= 0.00 AND score <= 100.00)),
    grade           VARCHAR(2)     NULL,
    status          VARCHAR(20)    NOT NULL CHECK (status IN ('ENROLLED', 'COMPLETED', 'DROPPED')),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student(student_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_enrollment_course  FOREIGN KEY (course_id)  REFERENCES course(course_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT uq_student_course     UNIQUE (student_id, course_id)
);

CREATE INDEX idx_enrollment_student ON enrollment(student_id);
CREATE INDEX idx_enrollment_course  ON enrollment(course_id);

-- ============================================================================
-- 2. SEED DATA (12 Students, 6 Courses, 16 Enrollments)
-- ============================================================================

INSERT INTO student (student_id, student_name, email, department, admission_date, gpa) VALUES
(101, 'Aarav Sharma',    'aarav.sharma@university.edu',    'Computer Science',       '2023-08-01', 8.90),
(102, 'Ananya Iyer',     'ananya.iyer@university.edu',     'Computer Science',       '2023-08-01', 9.40),
(103, 'Rohan Verma',     'rohan.verma@university.edu',     'Information Technology', '2024-01-15', 8.20),
(104, 'Priya Nair',      'priya.nair@university.edu',      'Electronics',            '2023-08-05', 8.75),
(105, 'Karthik Reddy',   'karthik.reddy@university.edu',   'Computer Science',       '2024-01-18', 7.80),
(106, 'Meera Krishnan',  'meera.krishnan@university.edu',  'Information Technology', '2024-07-10', 9.10),
(107, 'Arjun Patel',     'arjun.patel@university.edu',     'Mechanical',             '2023-08-12', 7.45),
(108, 'Sneha Kulkarni',  'sneha.kulkarni@university.edu',  'Electronics',            '2024-07-15', 8.60),
(109, 'Vikram Joshi',    'vikram.joshi@university.edu',    'Computer Science',       '2025-01-10', 8.05),
(110, 'Divya Menon',     'divya.menon@university.edu',     'Information Technology', '2024-07-20', 9.25),
(111, 'Aditya Rao',      'aditya.rao@university.edu',      'Mechanical',             '2025-01-12', 7.60),
(112, 'Niharika Bose',   'niharika.bose@university.edu',   'Electronics',            '2025-01-14', 8.35);

INSERT INTO course (course_id, course_code, course_name, department, credits, course_fee) VALUES
(201, 'CS101', 'Database Management Systems',    'Computer Science',       4, 5500.00),
(202, 'CS202', 'Data Structures and Algorithms', 'Computer Science',       4, 6000.00),
(203, 'IT301', 'Cloud Computing Essentials',     'Information Technology', 3, 5000.00),
(204, 'EC201', 'Embedded Systems Design',        'Electronics',            4, 6500.00),
(205, 'ME105', 'Engineering Mechanics',          'Mechanical',             3, 4200.00),
(206, 'CS405', 'Applied Machine Learning',       'Computer Science',       4, 7500.00);

INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, score, grade, status) VALUES
(1001, 101, 201, '2024-08-01', 91.50, 'A+', 'COMPLETED'),
(1002, 102, 201, '2024-08-01', 95.00, 'A+', 'COMPLETED'),
(1003, 103, 201, '2024-08-02', 84.00, 'A',  'COMPLETED'),
(1004, 106, 201, '2024-08-02', 88.50, 'A',  'COMPLETED'),
(1005, 101, 202, '2025-01-15', 86.00, 'A',  'COMPLETED'),
(1006, 102, 202, '2025-01-15', 92.00, 'A+', 'COMPLETED'),
(1007, 105, 202, '2025-01-16', 76.00, 'B',  'ENROLLED'),
(1008, 109, 202, '2025-01-16', 81.00, 'A',  'ENROLLED'),
(1009, 103, 203, '2024-08-05', 87.00, 'A',  'COMPLETED'),
(1010, 106, 203, '2024-08-05', 90.00, 'A+', 'COMPLETED'),
(1011, 110, 203, '2024-08-06', 93.50, 'A+', 'COMPLETED'),
(1012, 104, 204, '2024-08-04', 85.00, 'A',  'COMPLETED'),
(1013, 108, 204, '2025-01-18', 79.00, 'B+', 'ENROLLED'),
(1014, 110, 204, '2025-01-18', 82.00, 'A',  'ENROLLED'),
(1015, 107, 205, '2024-08-07', 72.50, 'B',  'COMPLETED'),
(1016, 104, 205, '2025-01-20', 74.00, 'B',  'ENROLLED');

-- ============================================================================
-- 3. SELECT QUERIES USING WHERE, IN, BETWEEN, AND LIKE
-- ============================================================================

-- Q1 (WHERE): High-achieving students with GPA >= 8.50
SELECT student_id, student_name, department, gpa
FROM student
WHERE gpa >= 8.50
ORDER BY gpa DESC, student_id ASC;

-- Q2 (IN): Students belonging to Computer Science or Information Technology
SELECT student_id, student_name, department, admission_date
FROM student
WHERE department IN ('Computer Science', 'Information Technology')
ORDER BY department ASC, student_name ASC;

-- Q3 (BETWEEN): Courses with fees between 5000.00 and 6500.00 (inclusive)
SELECT course_id, course_code, course_name, credits, course_fee
FROM course
WHERE course_fee BETWEEN 5000.00 AND 6500.00
ORDER BY course_fee ASC;

-- Q4 (LIKE): Students whose name starts with 'A'
SELECT student_id, student_name, email, department
FROM student
WHERE student_name LIKE 'A%'
ORDER BY student_name ASC;

-- Q5 (Combined WHERE + IN + BETWEEN + LIKE): Enrollments in courses containing 'Data'
--     with scores between 80.00 and 95.00 and status in ('ENROLLED', 'COMPLETED')
SELECT s.student_name, c.course_code, c.course_name, e.score, e.status
FROM enrollment e
INNER JOIN student s ON e.student_id = s.student_id
INNER JOIN course  c ON e.course_id  = c.course_id
WHERE c.course_name LIKE '%Data%'
  AND e.score BETWEEN 80.00 AND 95.00
  AND e.status IN ('ENROLLED', 'COMPLETED')
ORDER BY e.score DESC;

-- ============================================================================
-- 4. INNER JOIN AND LEFT JOIN QUERIES
-- ============================================================================

-- Q6 (INNER JOIN): Display enrolled students with their course information
--     (Students 111 & 112 and Course 206 are excluded because they have no matches)
SELECT e.enrollment_id,
       s.student_id,
       s.student_name,
       c.course_code,
       c.course_name,
       e.enrollment_date,
       e.score,
       e.status
FROM enrollment e
INNER JOIN student s ON e.student_id = s.student_id
INNER JOIN course  c ON e.course_id  = c.course_id
ORDER BY s.student_id ASC, c.course_code ASC;

-- Q7 (LEFT JOIN from student): Display ALL students, including unenrolled ones
SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_code,
       c.course_name,
       COALESCE(e.status, 'NOT_ENROLLED') AS enrollment_status
FROM student s
LEFT JOIN enrollment e ON s.student_id = e.student_id
LEFT JOIN course     c ON e.course_id  = c.course_id
ORDER BY s.student_id ASC, c.course_code ASC;

-- Q8 (LEFT JOIN from course): Display ALL courses, including courses with 0 students
SELECT c.course_id,
       c.course_code,
       c.course_name,
       s.student_id,
       s.student_name,
       e.status
FROM course c
LEFT JOIN enrollment e ON c.course_id  = e.course_id
LEFT JOIN student    s ON e.student_id = s.student_id
ORDER BY c.course_id ASC, s.student_id ASC;

-- ============================================================================
-- 5. COURSE-WISE REPORT USING GROUP BY, HAVING, COUNT, AND AVG
-- ============================================================================

-- Q9 (GROUP BY + COUNT + AVG): Full course-wise enrollment & score report
SELECT c.course_id,
       c.course_code,
       c.course_name,
       COUNT(e.enrollment_id)            AS total_enrollments,
       ROUND(AVG(e.score), 2)            AS avg_score,
       ROUND(AVG(c.course_fee), 2)       AS course_fee
FROM course c
LEFT JOIN enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_code, c.course_name
ORDER BY total_enrollments DESC, avg_score DESC;

-- Q10 (GROUP BY + HAVING + COUNT + AVG): Courses with at least 3 enrollments
--      and an average score of 83.00 or higher
SELECT c.course_id,
       c.course_code,
       c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments,
       ROUND(AVG(e.score), 2) AS avg_score
FROM course c
INNER JOIN enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_code, c.course_name
HAVING COUNT(e.enrollment_id) >= 3
   AND AVG(e.score) >= 83.00
ORDER BY avg_score DESC;

-- ============================================================================
-- 6. TRANSACTION DEMONSTRATION (ROLLBACK AND COMMIT IN test_college_db)
-- ============================================================================

-- 6A. ROLLBACK Demo: Test an accidental fee increase and deletion, then undo it
SELECT course_id, course_code, course_fee
FROM course
WHERE course_id = 205;

SELECT enrollment_id, student_id, course_id, status
FROM enrollment
WHERE enrollment_id = 1015;

BEGIN;

UPDATE course
SET course_fee = course_fee * 1.20
WHERE course_id = 205;

DELETE FROM enrollment
WHERE enrollment_id = 1015;

-- Uncommitted state visible inside the active transaction
SELECT course_id, course_code, course_fee AS uncommitted_fee
FROM course
WHERE course_id = 205;

SELECT COUNT(*) AS remaining_1015_inside_tx
FROM enrollment
WHERE enrollment_id = 1015;

ROLLBACK;

-- State verified after ROLLBACK (fee is 4200.00 again and enrollment 1015 is restored)
SELECT course_id, course_code, course_fee AS fee_after_rollback
FROM course
WHERE course_id = 205;

SELECT enrollment_id, student_id, course_id, status
FROM enrollment
WHERE enrollment_id = 1015;

-- 6B. COMMIT Demo: Enroll student 111 into course 206 and update GPA permanently
SELECT student_id, student_name, gpa
FROM student
WHERE student_id = 111;

SELECT COUNT(*) AS enrollments_for_111_before
FROM enrollment
WHERE student_id = 111;

BEGIN;

INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, score, grade, status)
VALUES (1017, 111, 206, '2025-02-01', 89.00, 'A', 'ENROLLED');

UPDATE student
SET gpa = 7.85
WHERE student_id = 111;

COMMIT;

-- State verified after COMMIT (changes are permanently persisted)
SELECT s.student_id, s.student_name, s.gpa, e.enrollment_id, c.course_code, e.status
FROM student s
INNER JOIN enrollment e ON s.student_id = e.student_id
INNER JOIN course     c ON e.course_id  = c.course_id
WHERE s.student_id = 111;
