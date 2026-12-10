package com.hcl.lab;

public class LabApp {

    public static final String SUPPLIED_STACK_TRACE = """
            Exception in thread "main" java.lang.NumberFormatException: For input string: "abc"
            \tat java.base/java.lang.NumberFormatException.forInputString(NumberFormatException.java:67)
            \tat java.base/java.lang.Integer.parseInt(Integer.java:662)
            \tat java.base/java.lang.Integer.parseInt(Integer.java:778)
            \tat com.hcl.lab.StudentScoreParser.parseScore(StudentScoreParser.java:24)
            \tat com.hcl.lab.ScoreService.loadBatch(ScoreService.java:15)
            \tat com.hcl.lab.LabApp.main(LabApp.java:12)
            """;

    public static void main(String[] args) {
        UserProfileFormatter formatter = new UserProfileFormatter();
        GradeEvaluator evaluator = new GradeEvaluator();

        String user = formatter.formatDisplayName("  aARAV   sharma  ");
        double pct = evaluator.calculatePercentage(45, 50);

        System.out.println("User       : " + user);
        System.out.printf("Percentage : %.2f%%%n", pct);

        String firstAppLine = StackTraceInspector
                .findFirstAppLine(SUPPLIED_STACK_TRACE, "com.hcl.lab.")
                .orElse("Not found");
        System.out.println("First app-level stack trace line: " + firstAppLine);
    }
}
