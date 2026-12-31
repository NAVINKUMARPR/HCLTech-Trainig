package com.hcl.assessment2;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Generates formatted text-block reports from student analytics and Optional lookups.
 */
public final class StudentReportGenerator {

    private StudentReportGenerator() {
    }

    /**
     * Produces a structured cohort report using Java Text Blocks (Java 15+)
     * and switch-expression grade mapping.
     */
    public static String buildCohortReport(
            List<Student> students,
            EvaluationStats stats,
            Map<Grade, Long> gradeCounts,
            double passingMarks) {

        Objects.requireNonNull(students, "students must not be null");
        Objects.requireNonNull(stats, "stats must not be null");
        Objects.requireNonNull(gradeCounts, "gradeCounts must not be null");

        String studentRows = students.stream()
                .sorted(Comparator.comparingDouble(Student::marks).reversed()
                        .thenComparing(Student::name))
                .map(student -> formatStudentRow(student, passingMarks))
                .collect(Collectors.joining("\n"));

        String gradeSummary = Arrays.stream(Grade.values())
                .map(grade -> "%-2s (%-17s): %d".formatted(
                        grade.symbol(),
                        grade.remark(),
                        gradeCounts.getOrDefault(grade, 0L)))
                .collect(Collectors.joining("\n"));

        return """
                ======================================================================
                           STUDENT ASSESSMENT REPORT (MODERN JAVA 8-21)
                ======================================================================
                Total Students   : %d
                Passing Criteria : >= %.1f marks
                Passed Students  : %d (%.1f%%)
                Highest Mark     : %.2f
                Average Mark     : %.2f

                --- Student Roster (Sorted by Marks Descending) ----------------------
                ID       | Name             | Marks | Grade | Status  | Remark
                ---------+------------------+-------+-------+---------+------------------
                %s

                --- Grade Distribution -----------------------------------------------
                %s
                ======================================================================
                """.formatted(
                stats.totalStudents(),
                passingMarks,
                stats.passedCount(),
                stats.passRatePercent(),
                stats.highestMark(),
                stats.averageMark(),
                studentRows,
                gradeSummary
        );
    }

    /**
     * Formats an Optional student search result cleanly without null checks.
     */
    public static String formatSearchResult(String query, Optional<Student> result) {
        return result
                .map(student -> """
                        Search Query : %s
                        Status       : FOUND
                        Details      : %s | %s | Marks: %.1f | Grade: %s (%s)
                        """.formatted(
                        query,
                        student.id(),
                        student.name(),
                        student.marks(),
                        student.grade().symbol(),
                        student.grade().remark()))
                .orElse("""
                        Search Query : %s
                        Status       : NOT FOUND
                        Details      : No matching student record exists.
                        """.formatted(query));
    }

    private static String formatStudentRow(Student student, double passingMarks) {
        Grade grade = student.grade();
        String status = student.hasPassed(passingMarks) ? "PASS" : "FAIL";
        return "%-8s | %-16s | %5.1f |  %-3s  | %-7s | %s".formatted(
                student.id(),
                student.name(),
                student.marks(),
                grade.symbol(),
                status,
                grade.remark()
        );
    }
}
