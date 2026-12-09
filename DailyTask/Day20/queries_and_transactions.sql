-- Day 20: 12 Filtering & Sorting Queries + Safe Transaction Practice
USE company_db;

-- Q1. Employees with salary between 50,000 and 80,000
SELECT emp_id, emp_name, salary
FROM employees
WHERE salary BETWEEN 50000 AND 80000
ORDER BY salary ASC;

-- Q2. Employees whose names start with 'A'
SELECT emp_id, emp_name, dept_id
FROM employees
WHERE emp_name LIKE 'A%'
ORDER BY emp_name;

-- Q3. Employees working in Engineering (10) or Finance (30)
SELECT emp_id, emp_name, dept_id, job_title
FROM employees
WHERE dept_id IN (10, 30);

-- Q4. Employees NOT in HR (20)
SELECT emp_id, emp_name, dept_id
FROM employees
WHERE dept_id NOT IN (20);

-- Q5. Top 5 highest-paid employees
SELECT emp_id, emp_name, job_title, salary
FROM employees
ORDER BY salary DESC
LIMIT 5;

-- Q6. Employees hired in 2024 or later (oldest hire first)
SELECT emp_id, emp_name, hire_date
FROM employees
WHERE hire_date >= '2024-01-01'
ORDER BY hire_date ASC;

-- Q7. Employees missing an email address
SELECT emp_id, emp_name, dept_id
FROM employees
WHERE email IS NULL;

-- Q8. Engineering employees earning more than 70,000
SELECT emp_id, emp_name, salary
FROM employees
WHERE dept_id = 10 AND salary > 70000
ORDER BY salary DESC;

-- Q9. Sort by department (ascending) then salary (highest first)
SELECT emp_id, emp_name, dept_id, salary
FROM employees
ORDER BY dept_id ASC, salary DESC;

-- Q10. Employees whose name contains 'an'
SELECT emp_id, emp_name
FROM employees
WHERE emp_name LIKE '%an%';

-- Q11. All unique job titles sorted A-Z
SELECT DISTINCT job_title
FROM employees
ORDER BY job_title ASC;

-- Q12. Employees earning under 45,000 OR working in Support (50)
SELECT emp_id, emp_name, dept_id, salary
FROM employees
WHERE salary < 45000 OR dept_id = 50
ORDER BY salary ASC;


-- =============================================================================
-- Safe Updates in a Transaction (Test -> Check -> Rollback or Commit)
-- =============================================================================

-- Practice 1: Test an update, check it, and undo with ROLLBACK
START TRANSACTION;

SELECT emp_id, emp_name, salary FROM employees WHERE dept_id = 50;

UPDATE employees
SET salary = salary * 1.10
WHERE dept_id = 50;

SELECT emp_id, emp_name, salary FROM employees WHERE dept_id = 50;

ROLLBACK; -- Undoes the 10% raise safely

-- Practice 2: Safe single-row update and save with COMMIT
START TRANSACTION;

SELECT emp_id, emp_name, email FROM employees WHERE emp_id = 104;

UPDATE employees
SET email = 'aditi.verma@company.com'
WHERE emp_id = 104;

SELECT emp_id, emp_name, email FROM employees WHERE emp_id = 104;

COMMIT; -- Permanently saves the change
