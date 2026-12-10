package com.hcl.lab;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LabExerciseTest {

    @Test
    void formatsDisplayNameWithCommonsLang() {
        UserProfileFormatter formatter = new UserProfileFormatter();
        assertEquals("Aarav sharma", formatter.formatDisplayName("  aARAV   sharma  "));
        assertEquals("Guest", formatter.formatDisplayName("   "));
    }

    @Test
    void calculatesPercentageAccurately() {
        GradeEvaluator evaluator = new GradeEvaluator();
        assertEquals(90.0, evaluator.calculatePercentage(45, 50), 0.01);
    }

    @Test
    void findsFirstApplicationLineInSuppliedStackTrace() {
        String firstLine = StackTraceInspector
                .findFirstAppLine(LabApp.SUPPLIED_STACK_TRACE, "com.hcl.lab.")
                .orElseThrow();
        assertEquals("at com.hcl.lab.StudentScoreParser.parseScore(StudentScoreParser.java:24)", firstLine);
    }
}
