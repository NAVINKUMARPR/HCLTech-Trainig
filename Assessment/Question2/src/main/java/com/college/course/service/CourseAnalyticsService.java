package com.college.course.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

public class CourseAnalyticsService {

    public void findStudentsByDepartment(Connection conn, String department) throws SQLException {
        String sql = """
                SELECT student_id, student_name, department, email, admission_date
                FROM student
                WHERE department = ?
                ORDER BY student_id
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department);
            printResultSet("=== 1. Students in Department: " + department + " (WHERE) ===", ps.executeQuery());
        }
    }

    public void findCoursesByFeeRange(Connection conn, BigDecimal minFee, BigDecimal maxFee) throws SQLException {
        String sql = """
                SELECT course_id, course_name, category, course_fee
                FROM course
                WHERE course_fee BETWEEN ? AND ?
                ORDER BY course_fee
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, minFee);
            ps.setBigDecimal(2, maxFee);
            printResultSet("=== 2. Courses with Fee Between Rs." + minFee + " and Rs." + maxFee + " (BETWEEN) ===",
                    ps.executeQuery());
        }
    }

    public void findStudentsInMultipleCourses(Connection conn) throws SQLException {
        String sql = """
                SELECT s.student_id, s.student_name, s.department, COUNT(e.course_id) AS enrolled_courses
                FROM student s
                INNER JOIN enrollment e ON s.student_id = e.student_id
                GROUP BY s.student_id, s.student_name, s.department
                HAVING COUNT(e.course_id) > 1
                ORDER BY enrolled_courses DESC, s.student_id
                """;
        executeAndPrint(conn, "=== 3. Students Enrolled in Multiple Courses (INNER JOIN) ===", sql);
    }

    public void findAllStudentsWithEnrollments(Connection conn) throws SQLException {
        String sql = """
                SELECT s.student_id, s.student_name, s.department, e.enrollment_id, c.course_name, e.status
                FROM student s
                LEFT JOIN enrollment e ON s.student_id = e.student_id
                LEFT JOIN course c ON e.course_id = c.course_id
                ORDER BY s.student_id, e.enrollment_id
                """;
        executeAndPrint(conn, "=== 4. All Students Including Unenrolled (LEFT JOIN) ===", sql);
    }

    public void getCourseWiseEnrollmentReport(Connection conn) throws SQLException {
        String sql = """
                SELECT c.course_id, c.course_name, c.category, COUNT(e.enrollment_id) AS total_enrollments
                FROM course c
                LEFT JOIN enrollment e ON c.course_id = e.course_id
                GROUP BY c.course_id, c.course_name, c.category
                ORDER BY total_enrollments DESC, c.course_id
                """;
        executeAndPrint(conn, "=== 5. Course-Wise Enrollment Report (GROUP BY & COUNT) ===", sql);
    }

    public void findPopularCourses(Connection conn, int minEnrollments) throws SQLException {
        String sql = """
                SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS total_enrollments
                FROM course c
                INNER JOIN enrollment e ON c.course_id = e.course_id
                GROUP BY c.course_id, c.course_name
                HAVING COUNT(e.enrollment_id) > ?
                ORDER BY total_enrollments DESC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, minEnrollments);
            printResultSet("=== 6. Courses Having More Than " + minEnrollments + " Enrollments (HAVING) ===",
                    ps.executeQuery());
        }
    }

    public void getTotalSuccessfulRevenue(Connection conn) throws SQLException {
        String sql = """
                SELECT COALESCE(SUM(amount), 0.00) AS total_successful_revenue
                FROM payment
                WHERE payment_status = 'SUCCESS'
                """;
        executeAndPrint(conn, "=== 7. Total Revenue from Successful Payments (SUM) ===", sql);
    }

    public void queryEnrollmentPaymentView(Connection conn) throws SQLException {
        String sql = """
                SELECT student_name, course_name, enrollment_date, payment_status
                FROM vw_student_enrollment_payment
                ORDER BY enrollment_date, student_name
                """;
        executeAndPrint(conn, "=== 8. Enrollment & Payment View (VIEW) ===", sql);
    }

    public void findStudentsWithIncompletePayment(Connection conn) throws SQLException {
        String sql = """
                SELECT s.student_id, s.student_name, s.email, c.course_name, e.enrollment_id,
                       COALESCE(p.payment_status, 'NOT_PAID') AS payment_status
                FROM enrollment e
                INNER JOIN student s ON e.student_id = s.student_id
                INNER JOIN course c ON e.course_id = c.course_id
                LEFT JOIN payment p ON e.enrollment_id = p.enrollment_id
                WHERE p.payment_id IS NULL OR p.payment_status <> 'SUCCESS'
                ORDER BY s.student_id, e.enrollment_id
                """;
        executeAndPrint(conn, "=== 9. Students Enrolled Without Completed Payment ===", sql);
    }

    public void demonstrateTransactions(Connection conn) throws SQLException {
        System.out.println("\n=== 10. Transaction Demo (COMMIT & ROLLBACK) ===");
        boolean originalAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try {
            // Case A: Valid enrollment + payment -> COMMIT
            insertEnrollment(conn, 1017, 11, 105, Date.valueOf("2025-02-01"), "ACTIVE");
            insertPayment(conn, 5016, 1017, new BigDecimal("3500.00"), Date.valueOf("2025-02-01"), "SUCCESS");
            conn.commit();
            System.out.println("Transaction 1 COMMITTED (enrollment_id=1017, payment_id=5016).");

            // Case B: Insert enrollment, then fail before payment -> ROLLBACK
            try {
                insertEnrollment(conn, 1018, 12, 104, Date.valueOf("2025-02-02"), "ACTIVE");
                // Trigger CHECK constraint failure (negative amount) to force rollback
                insertPayment(conn, 5017, 1018, new BigDecimal("-500.00"), Date.valueOf("2025-02-02"), "FAILED");
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                System.out.println("Transaction 2 ROLLED BACK due to error: " + ex.getMessage().split("\n")[0]);
            }

            // Verify 1017 exists and 1018 does NOT exist
            executeAndPrint(conn, "Post-Transaction Enrollment Check (IDs >= 1017)",
                    "SELECT enrollment_id, student_id, course_id, status FROM enrollment WHERE enrollment_id >= 1017");
        } finally {
            conn.setAutoCommit(originalAutoCommit);
        }
    }

    private void insertEnrollment(Connection conn, int id, int studentId, int courseId, Date date, String status)
            throws SQLException {
        String sql = "INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, studentId);
            ps.setInt(3, courseId);
            ps.setDate(4, date);
            ps.setString(5, status);
            ps.executeUpdate();
        }
    }

    private void insertPayment(Connection conn, int id, int enrollmentId, BigDecimal amount, Date date, String status)
            throws SQLException {
        String sql = "INSERT INTO payment (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, enrollmentId);
            ps.setBigDecimal(3, amount);
            ps.setDate(4, date);
            ps.setString(5, status);
            ps.executeUpdate();
        }
    }

    private void executeAndPrint(Connection conn, String title, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            printResultSet(title, rs);
        }
    }

    private void printResultSet(String title, ResultSet rs) throws SQLException {
        System.out.println("\n" + title);
        ResultSetMetaData meta = rs.getMetaData();
        int cols = meta.getColumnCount();

        StringBuilder header = new StringBuilder();
        for (int i = 1; i <= cols; i++) {
            header.append(String.format("%-28s", meta.getColumnLabel(i)));
        }
        System.out.println(header);
        System.out.println("-".repeat(cols * 28));

        boolean hasRows = false;
        while (rs.next()) {
            hasRows = true;
            StringBuilder row = new StringBuilder();
            for (int i = 1; i <= cols; i++) {
                Object val = rs.getObject(i);
                row.append(String.format("%-28s", val == null ? "NULL" : val.toString()));
            }
            System.out.println(row);
        }
        if (!hasRows) {
            System.out.println("(No records found)");
        }
    }
}
