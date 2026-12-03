package com.hcl.assessment1;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Entry point for Assignment 1:
 * Filters students (>= 50 marks) via Predicate, formats via Function, and prints via Consumer.
 */
public class StudentAssessmentApp {

    private static final double PASSING_MARKS = 50.0;
    private static final double DISTINCTION_MARKS = 75.0;

    public static void main(String[] args) {
        List<Student> students = StudentRepository.findAll();

        // Core functional interfaces
        Predicate<Student> scored50OrAbove = StudentProcessor.scoredAtLeast(PASSING_MARKS);
        Function<Student, String> displayFormatter = StudentProcessor.toDisplayRow();
        Consumer<String> consolePrinter = System.out::println;

        Comparator<Student> byMarksDescThenName =
                Comparator.comparingDouble(Student::marks).reversed()
                        .thenComparing(Student::name);

        System.out.println("=== Total Students Enrolled: " + students.size() + " ===\n");

        System.out.println("--- Passed Students (Marks >= 50, sorted by marks) ---");
        long passedCount = StudentProcessor.processSorted(
                students,
                scored50OrAbove,
                byMarksDescThenName,
                displayFormatter,
                consolePrinter
        );
        System.out.println("Total Passed: " + passedCount + "\n");

        // Composing Predicates with .and() and .negate()
        Predicate<Student> distinction =
                scored50OrAbove.and(StudentProcessor.scoredAtLeast(DISTINCTION_MARKS));

        System.out.println("--- Distinction Students (Marks >= 75) ---");
        long distinctionCount = StudentProcessor.processSorted(
                students,
                distinction,
                byMarksDescThenName,
                displayFormatter,
                consolePrinter
        );
        System.out.println("Total Distinction: " + distinctionCount + "\n");

        System.out.println("--- Needs Improvement (Marks < 50) ---");
        long failedCount = StudentProcessor.processSorted(
                students,
                scored50OrAbove.negate(),
                byMarksDescThenName,
                displayFormatter.andThen(row -> "[RETENTION] " + row),
                consolePrinter
        );
        System.out.println("Total Below 50: " + failedCount);
    }
}
