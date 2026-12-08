-- Day 19: Simple 3NF Schema for College Registrations

CREATE TABLE students (
    student_id   VARCHAR(10) PRIMARY KEY,
    student_name VARCHAR(50) NOT NULL
);

CREATE TABLE faculty (
    faculty_id   VARCHAR(10) PRIMARY KEY,
    faculty_name VARCHAR(50) NOT NULL
);

CREATE TABLE courses (
    course_id   VARCHAR(10) PRIMARY KEY,
    course_name VARCHAR(50) NOT NULL,
    course_fee  DECIMAL(10, 2) NOT NULL,
    faculty_id  VARCHAR(10) NOT NULL,
    FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id)
);

CREATE TABLE registrations (
    reg_id      VARCHAR(10) PRIMARY KEY,
    student_id  VARCHAR(10) NOT NULL,
    total_fee   DECIMAL(10, 2) NOT NULL,
    paid_status VARCHAR(20) NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id)
);

CREATE TABLE registration_courses (
    reg_id    VARCHAR(10) NOT NULL,
    course_id VARCHAR(10) NOT NULL,
    PRIMARY KEY (reg_id, course_id),
    FOREIGN KEY (reg_id) REFERENCES registrations(reg_id),
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);
