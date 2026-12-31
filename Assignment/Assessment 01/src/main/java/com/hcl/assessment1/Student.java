package com.hcl.assessment1;

/**
 * Immutable domain record representing a student and their assessment marks.
 * Enforces valid ID, non-blank name, and marks within [0, 100].
 */
public record Student(String id, String name, double marks) {

    public static final double MIN_MARKS = 0.0;
    public static final double MAX_MARKS = 100.0;

    public Student {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Student ID must not be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be null or blank.");
        }
        if (Double.isNaN(marks) || marks < MIN_MARKS || marks > MAX_MARKS) {
            throw new IllegalArgumentException(
                    "Marks must be between " + MIN_MARKS + " and " + MAX_MARKS + ", got: " + marks);
        }
        id = id.trim();
        name = name.trim();
    }

    /** Returns the letter grade corresponding to the student's marks. */
    public String grade() {
        if (marks >= 90) return "A+";
        if (marks >= 80) return "A";
        if (marks >= 70) return "B";
        if (marks >= 60) return "C";
        if (marks >= 50) return "D";
        return "F";
    }
}
