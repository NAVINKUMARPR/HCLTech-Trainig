package com.hcl.assessment.service;

import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Pure business logic for computing letter grades, pass status, and class averages.
 */
@Component
public class GradeCalculator {

    public static final int PASS_MARK = 50;
    public static final int DISTINCTION_MARK = 75;

    public String calculateGrade(int marks) {
        validateMarks(marks);
        if (marks >= DISTINCTION_MARK) {
            return "A";
        }
        if (marks >= PASS_MARK) {
            return "B";
        }
        return "F";
    }

    public boolean isPassing(int marks) {
        validateMarks(marks);
        return marks >= PASS_MARK;
    }

    public double calculateAverage(List<Integer> marksList) {
        if (marksList == null || marksList.isEmpty()) {
            throw new IllegalArgumentException("Marks list must not be null or empty");
        }
        long sum = 0;
        for (Integer mark : marksList) {
            if (mark == null) {
                throw new IllegalArgumentException("Marks list must not contain null entries");
            }
            validateMarks(mark);
            sum += mark;
        }
        double avg = (double) sum / marksList.size();
        return Math.round(avg * 100.0) / 100.0;
    }

    private void validateMarks(int marks) {
        if (marks < 0 || marks > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100, got: " + marks);
        }
    }
}
