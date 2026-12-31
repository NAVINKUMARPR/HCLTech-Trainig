package com.hcl.assessment2;

/**
 * Grade tiers mapped from numeric marks using a modern Java switch expression.
 */
public enum Grade {
    A_PLUS("A+", "Outstanding"),
    A("A", "Excellent"),
    B("B", "Very Good"),
    C("C", "Good"),
    D("D", "Pass"),
    F("F", "Needs Improvement");

    private final String symbol;
    private final String remark;

    Grade(String symbol, String remark) {
        this.symbol = symbol;
        this.remark = remark;
    }

    public String symbol() {
        return symbol;
    }

    public String remark() {
        return remark;
    }

    /**
     * Maps marks in [0, 100] to a Grade using a Java switch expression.
     */
    public static Grade fromMarks(double marks) {
        if (Double.isNaN(marks) || marks < 0.0 || marks > 100.0) {
            throw new IllegalArgumentException("Marks must be between 0.0 and 100.0, got: " + marks);
        }
        return switch ((int) marks / 10) {
            case 10, 9 -> A_PLUS;
            case 8 -> A;
            case 7 -> B;
            case 6 -> C;
            case 5 -> D;
            default -> F;
        };
    }
}
