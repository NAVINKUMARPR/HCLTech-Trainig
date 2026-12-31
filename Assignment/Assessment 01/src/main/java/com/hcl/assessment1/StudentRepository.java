package com.hcl.assessment1;

import java.util.List;

/**
 * Provides an immutable sample collection of students (12 records)
 * covering boundary scores (0, 49.5, 50.0, 100.0) and typical distributions.
 */
public final class StudentRepository {

    private static final List<Student> SAMPLE_STUDENTS = List.of(
            new Student("STU-101", "Aarav Sharma", 92.5),
            new Student("STU-102", "Priya Nair", 78.0),
            new Student("STU-103", "Rohan Verma", 45.0),
            new Student("STU-104", "Sneha Iyer", 50.0),     // Exact pass boundary
            new Student("STU-105", "Karthik Raj", 84.5),
            new Student("STU-106", "Ananya Das", 33.0),
            new Student("STU-107", "Vikram Singh", 66.0),
            new Student("STU-108", "Meera Joshi", 49.5),    // Just below pass boundary
            new Student("STU-109", "Dev Patel", 88.0),
            new Student("STU-110", "Neha Kulkarni", 58.5),
            new Student("STU-111", "Siddharth Rao", 100.0), // Top score boundary
            new Student("STU-112", "Pooja Menon", 41.0)
    );

    private StudentRepository() {
    }

    /** Returns an unmodifiable list of sample students. */
    public static List<Student> findAll() {
        return SAMPLE_STUDENTS;
    }
}
