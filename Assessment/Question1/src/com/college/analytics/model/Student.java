package com.college.analytics.model;

public class Student {

    private final int studentId;
    private final String studentName;
    private final String department;
    private final int semester;

    private final int marks1;
    private final int marks2;
    private final int marks3;

    // Constructor
    public Student(int studentId, String studentName,
            String department, int semester,
            int marks1, int marks2, int marks3) {

        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.semester = semester;

        this.marks1 = marks1;
        this.marks2 = marks2;
        this.marks3 = marks3;
    }

    // Getter methods
    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public int getSemester() {
        return semester;
    }

    public int getMarks1() {
        return marks1;
    }

    public int getMarks2() {
        return marks2;
    }

    public int getMarks3() {
        return marks3;
    }

    // Calculate total marks
    public int getTotalMarks() {
        return marks1 + marks2 + marks3;
    }

    public double getPercentage() {
        return getTotalMarks() / 3.0;
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %d | Name: %-8s | Dept: %-4s | Sem: %d | Marks: [%d, %d, %d] | Total: %d | Percentage: %.2f%%",
                studentId, studentName, department, semester,
                marks1, marks2, marks3, getTotalMarks(), getPercentage()
        );
    }
}
