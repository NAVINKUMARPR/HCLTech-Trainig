package com.hcl.assessment2;

/**
 * Immutable summary metrics produced by a single-pass Stream evaluation.
 */
public record EvaluationStats(
        long totalStudents,
        long passedCount,
        double highestMark,
        double averageMark
) {
    public double passRatePercent() {
        return totalStudents == 0 ? 0.0 : (passedCount * 100.0) / totalStudents;
    }
}
