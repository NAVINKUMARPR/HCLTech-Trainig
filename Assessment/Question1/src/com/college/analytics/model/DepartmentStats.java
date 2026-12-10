package com.college.analytics.model;

public record DepartmentStats(
        String department,
        int studentCount,
        double averageTotalMarks,
        double averagePercentage,
        long above75Count,
        Student topper
) {
    @Override
    public String toString() {
        String topperInfo = topper != null
                ? String.format("%s (%d marks, %.2f%%)",
                        topper.getStudentName(), topper.getTotalMarks(), topper.getPercentage())
                : "N/A";
        return String.format(
                "Department: %-4s | Students: %d | Avg Total: %.2f | Avg %%: %.2f%% | >75%% Count: %d | Topper: %s",
                department, studentCount, averageTotalMarks, averagePercentage, above75Count, topperInfo
        );
    }
}
