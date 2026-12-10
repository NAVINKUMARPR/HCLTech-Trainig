-- ==========================================================
-- 01_schema.sql : Tables, Constraints, Indexes, and View
-- Compatible with H2, MySQL 8+, and PostgreSQL
-- ==========================================================

DROP VIEW IF EXISTS vw_student_enrollment_payment;
DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS enrollment;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS student;

CREATE TABLE student (
    student_id     INT PRIMARY KEY,
    student_name   VARCHAR(100) NOT NULL,
    department     VARCHAR(50)  NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE         NOT NULL
);

CREATE TABLE course (
    course_id   INT PRIMARY KEY,
    course_name VARCHAR(100)   NOT NULL,
    category    VARCHAR(50)    NOT NULL,
    course_fee  DECIMAL(10, 2) NOT NULL CHECK (course_fee > 0)
);

CREATE TABLE enrollment (
    enrollment_id   INT PRIMARY KEY,
    student_id      INT         NOT NULL,
    course_id       INT         NOT NULL,
    enrollment_date DATE        NOT NULL,
    status          VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student(student_id),
    CONSTRAINT fk_enrollment_course  FOREIGN KEY (course_id)  REFERENCES course(course_id),
    CONSTRAINT uq_student_course     UNIQUE (student_id, course_id)
);

CREATE TABLE payment (
    payment_id     INT PRIMARY KEY,
    enrollment_id  INT            NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL CHECK (amount >= 0),
    payment_date   DATE           NOT NULL,
    payment_status VARCHAR(20)    NOT NULL CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED')),
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollment(enrollment_id)
);

-- Index to improve student enrollment search performance
CREATE INDEX idx_enrollment_student_id ON enrollment(student_id);
CREATE INDEX idx_enrollment_course_id  ON enrollment(course_id);

-- View displaying student name, course name, enrollment date, and payment status
CREATE VIEW vw_student_enrollment_payment AS
SELECT
    s.student_name,
    c.course_name,
    e.enrollment_date,
    COALESCE(p.payment_status, 'NOT_PAID') AS payment_status
FROM enrollment e
INNER JOIN student s ON e.student_id = s.student_id
INNER JOIN course  c ON e.course_id  = c.course_id
LEFT  JOIN payment p ON e.enrollment_id = p.enrollment_id;
