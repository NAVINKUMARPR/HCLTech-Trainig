package com.college.course;

import com.college.course.config.DatabaseConfig;
import com.college.course.service.CourseAnalyticsService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        CourseAnalyticsService service = new CourseAnalyticsService();

        try (Connection conn = DatabaseConfig.getConnection()) {
            DatabaseConfig.initializeDatabase(conn);

            service.findStudentsByDepartment(conn, "CSE");
            service.findCoursesByFeeRange(conn, new BigDecimal("5000.00"), new BigDecimal("20000.00"));
            service.findStudentsInMultipleCourses(conn);
            service.findAllStudentsWithEnrollments(conn);
            service.getCourseWiseEnrollmentReport(conn);
            service.findPopularCourses(conn, 3);
            service.getTotalSuccessfulRevenue(conn);
            service.queryEnrollmentPaymentView(conn);
            service.findStudentsWithIncompletePayment(conn);
            service.demonstrateTransactions(conn);
        } catch (SQLException ex) {
            System.err.println("Database error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
