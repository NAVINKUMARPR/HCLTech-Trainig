-- Day 20: MySQL Employees & Departments Setup (5 departments + 30 employees)

CREATE DATABASE IF NOT EXISTS company_db;
USE company_db;

DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;

CREATE TABLE departments (
    dept_id   INT PRIMARY KEY,
    dept_name VARCHAR(50) NOT NULL,
    location  VARCHAR(50) NOT NULL
);

CREATE TABLE employees (
    emp_id    INT PRIMARY KEY,
    emp_name  VARCHAR(60) NOT NULL,
    email     VARCHAR(80) NULL,
    dept_id   INT NOT NULL,
    job_title VARCHAR(50) NOT NULL,
    salary    DECIMAL(10, 2) NOT NULL,
    hire_date DATE NOT NULL,
    FOREIGN KEY (dept_id) REFERENCES departments(dept_id)
);

INSERT INTO departments (dept_id, dept_name, location) VALUES
(10, 'Engineering', 'Bengaluru'),
(20, 'HR',          'Chennai'),
(30, 'Finance',     'Mumbai'),
(40, 'Sales',       'Delhi'),
(50, 'Support',     'Hyderabad');

INSERT INTO employees (emp_id, emp_name, email, dept_id, job_title, salary, hire_date) VALUES
(101, 'Aarav Sharma',    'aarav@company.com',   10, 'Software Engineer',   75000.00, '2023-03-15'),
(102, 'Ananya Iyer',     'ananya@company.com',  10, 'Senior Developer',    92000.00, '2021-07-10'),
(103, 'Arjun Reddy',     'arjun@company.com',   40, 'Sales Executive',     48000.00, '2024-01-20'),
(104, 'Aditi Verma',     NULL,                  20, 'HR Specialist',       52000.00, '2023-11-05'),
(105, 'Bhavna Nair',     'bhavna@company.com',  30, 'Accountant',          58000.00, '2022-06-12'),
(106, 'Charan Das',      'charan@company.com',  50, 'Support Analyst',     40000.00, '2024-05-01'),
(107, 'Deepak Patel',    'deepak@company.com',  10, 'DevOps Engineer',     85000.00, '2022-02-18'),
(108, 'Divya Menon',     'divya@company.com',   20, 'HR Manager',          78000.00, '2020-09-25'),
(109, 'Eshan Gupta',     'eshan@company.com',   40, 'Sales Manager',       82000.00, '2021-04-14'),
(110, 'Farah Khan',      NULL,                  30, 'Financial Analyst',   64000.00, '2024-02-10'),
(111, 'Gaurav Joshi',    'gaurav@company.com',  10, 'QA Engineer',         56000.00, '2023-08-19'),
(112, 'Harini Rao',      'harini@company.com',  50, 'Support Lead',        54000.00, '2022-10-03'),
(113, 'Ishaan Malhotra', 'ishaan@company.com',  10, 'Backend Developer',   71000.00, '2024-06-15'),
(114, 'Jaya Kulkarni',   'jaya@company.com',    30, 'Finance Manager',     95000.00, '2019-12-01'),
(115, 'Karan Mehta',     'karan@company.com',   40, 'Sales Executive',     46000.00, '2024-03-22'),
(116, 'Lavanya Pillai',  'lavanya@company.com', 10, 'Tech Lead',           105000.00,'2020-01-11'),
(117, 'Manish Tiwari',   NULL,                  50, 'Support Analyst',     38000.00, '2025-01-08'),
(118, 'Neha Kapoor',     'neha@company.com',    20, 'Recruiter',           49000.00, '2023-05-16'),
(119, 'Omkar Deshmukh',  'omkar@company.com',   10, 'Frontend Developer',  68000.00, '2024-07-01'),
(120, 'Pooja Bansal',    'pooja@company.com',   30, 'Accountant',          55000.00, '2023-09-12'),
(121, 'Rahul Sinha',     'rahul@company.com',   40, 'Account Manager',     69000.00, '2022-11-28'),
(122, 'Sneha Krishnan',  'sneha@company.com',   10, 'Software Engineer',   73000.00, '2024-04-04'),
(123, 'Tarun Bose',      'tarun@company.com',   50, 'Support Analyst',     42000.00, '2024-08-19'),
(124, 'Uma Sankar',      'uma@company.com',     20, 'HR Specialist',       51000.00, '2022-03-07'),
(125, 'Varun Shetty',    'varun@company.com',   10, 'QA Engineer',         59000.00, '2023-01-23'),
(126, 'Akash Verma',     'akash@company.com',   40, 'Sales Executive',     47000.00, '2024-09-10'),
(127, 'Ritika Sen',      'ritika@company.com',  30, 'Financial Analyst',   66000.00, '2023-04-17'),
(128, 'Siddharth Roy',   'sid@company.com',     10, 'Senior Developer',    94000.00, '2021-02-09'),
(129, 'Tanvi Hegde',     'tanvi@company.com',   50, 'Support Analyst',     41000.00, '2024-11-12'),
(130, 'Yash Agarwal',    'yash@company.com',    40, 'Account Manager',     72000.00, '2022-08-30');
