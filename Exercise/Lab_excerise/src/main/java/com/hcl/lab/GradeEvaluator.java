package com.hcl.lab;

/**
 * Evaluates exam percentages (initially contains an integer-division bug for debugging).
 */
public class GradeEvaluator {

    public double calculatePercentage(int obtained, int total) {
        if (total <= 0) {
            throw new IllegalArgumentException("Total marks must be positive.");
        }
        // Fix: multiply by 100.0 (floating-point) before dividing so 45 / 50 is not truncated to 0
        double percentage = (obtained * 100.0) / total;
        return percentage;
    }
}
