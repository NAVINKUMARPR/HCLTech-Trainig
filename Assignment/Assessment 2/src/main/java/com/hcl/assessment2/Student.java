package com.hcl.assessment2;

/**
 * Immutable student record enforcing valid ID, non-blank name, and marks in [0, 100].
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

    public Grade grade() {
        return Grade.fromMarks(marks);
    }

    public boolean hasPassed(double passingMarks) {
        return marks >= passingMarks;
    }
}
