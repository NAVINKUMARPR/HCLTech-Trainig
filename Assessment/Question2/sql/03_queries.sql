-- ==========================================================
-- 03_queries.sql : Analytics Queries, View, and Transactions
-- ==========================================================

-- 1. Retrieve students belonging to a particular department using WHERE
SELECT student_id, student_name, department, email, admission_date
FROM student
WHERE department = 'CSE'
ORDER BY student_id;

-- 2. Display courses with fees between 5,000 and 20,000 using BETWEEN
SELECT course_id, course_name, category, course_fee
FROM course
WHERE course_fee BETWEEN 5000.00 AND 20000.00
ORDER BY course_fee;

-- 3. Retrieve students enrolled in multiple courses using INNER JOIN
SELECT
    s.student_id,
    s.student_name,
    s.department,
    COUNT(e.course_id) AS enrolled_courses
FROM student s
INNER JOIN enrollment e ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name, s.department
HAVING COUNT(e.course_id) > 1
ORDER BY enrolled_courses DESC, s.student_id;

-- 4. Display all students, including those with no enrollments, using LEFT JOIN
SELECT
    s.student_id,
    s.student_name,
    s.department,
    e.enrollment_id,
    c.course_name,
    e.status
FROM student s
LEFT JOIN enrollment e ON s.student_id = e.student_id
LEFT JOIN course     c ON e.course_id  = c.course_id
ORDER BY s.student_id, e.enrollment_id;

-- 5. Course-wise enrollment report using GROUP BY and COUNT()
SELECT
    c.course_id,
    c.course_name,
    c.category,
    COUNT(e.enrollment_id) AS total_enrollments
FROM course c
LEFT JOIN enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category
ORDER BY total_enrollments DESC, c.course_id;

-- 6. Courses having more than 3 enrollments using HAVING
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_enrollments
FROM course c
INNER JOIN enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3
ORDER BY total_enrollments DESC;

-- 7. Total revenue collected from successful payments using SUM()
SELECT COALESCE(SUM(amount), 0.00) AS total_successful_revenue
FROM payment
WHERE payment_status = 'SUCCESS';

-- 8. Query the VIEW created in 01_schema.sql
SELECT student_name, course_name, enrollment_date, payment_status
FROM vw_student_enrollment_payment
ORDER BY enrollment_date, student_name;

-- 9. Identify students who enrolled but have not completed payment
SELECT
    s.student_id,
    s.student_name,
    s.email,
    c.course_name,
    e.enrollment_id,
    COALESCE(p.payment_status, 'NOT_PAID') AS payment_status
FROM enrollment e
INNER JOIN student s ON e.student_id = s.student_id
INNER JOIN course  c ON e.course_id  = c.course_id
LEFT  JOIN payment p ON e.enrollment_id = p.enrollment_id
WHERE p.payment_id IS NULL OR p.payment_status <> 'SUCCESS'
ORDER BY s.student_id, e.enrollment_id;

-- 10a. Transaction Demo: COMMIT (enroll student 11 in course 105 with payment)
BEGIN;
INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES (1017, 11, 105, '2025-02-01', 'ACTIVE');
INSERT INTO payment (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES (5016, 1017, 3500.00, '2025-02-01', 'SUCCESS');
COMMIT;

-- 10b. Transaction Demo: ROLLBACK (attempt enrollment + roll back)
BEGIN;
INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES (1018, 12, 104, '2025-02-02', 'ACTIVE');
ROLLBACK;
