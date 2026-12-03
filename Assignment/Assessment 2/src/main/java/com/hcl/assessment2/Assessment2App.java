package com.hcl.assessment2;

import java.util.List;
import java.util.Map;

/**
 * Entry point for Assignment 2 — Modern Java (8–21).
 */
public class Assessment2App {

    private static final double PASSING_MARKS = 50.0;

    public static void main(String[] args) {
        List<Student> cohort = List.of(
                new Student("STU-101", "Aarav Sharma", 92.5),
                new Student("STU-102", "Priya Nair", 78.0),
                new Student("STU-103", "Rohan Verma", 45.0),
                new Student("STU-104", "Sneha Iyer", 50.0),
                new Student("STU-105", "Karthik Raj", 84.5),
                new Student("STU-106", "Ananya Das", 33.0),
                new Student("STU-107", "Vikram Singh", 66.0),
                new Student("STU-108", "Meera Joshi", 49.5),
                new Student("STU-109", "Dev Patel", 88.0),
                new Student("STU-110", "Neha Kulkarni", 58.5),
                new Student("STU-111", "Siddharth Rao", 100.0),
                new Student("STU-112", "Pooja Menon", 60.0)
        );

        StudentAnalyticsService service = new StudentAnalyticsService(cohort);

        // 1. Single-pass Stream pipeline (passed count, highest mark, average mark)
        EvaluationStats stats = service.calculateStats(PASSING_MARKS);
        Map<Grade, Long> gradeBreakdown = service.gradeBreakdown();

        // 2. Text-block report with switch-expression grading
        String report = StudentReportGenerator.buildCohortReport(
                service.getAllStudents(), stats, gradeBreakdown, PASSING_MARKS);
        System.out.println(report);

        // 3. Optional-based safe student lookups
        System.out.println("--- Optional Student Search Demo -------------------------------------");
        List<String> idQueries = List.of("STU-104", " stu-101 ", "STU-999");
        idQueries.forEach(query ->
                System.out.print(StudentReportGenerator.formatSearchResult(query, service.findById(query))));

        service.findByNameIgnoreCase("Priya Nair")
                .ifPresentOrElse(
                        student -> System.out.println("Name Lookup  : Found -> " + student.name()
                                + " (" + student.grade().symbol() + ")"),
                        () -> System.out.println("Name Lookup  : Student not found")
                );

        service.findByNameIgnoreCase("Unknown Student")
                .ifPresentOrElse(
                        student -> System.out.println("Name Lookup  : Found -> " + student.name()),
                        () -> System.out.println("Name Lookup  : 'Unknown Student' safely handled (no result)")
                );
    }
}
