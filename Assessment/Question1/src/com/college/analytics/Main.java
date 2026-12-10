package com.college.analytics;

import com.college.analytics.model.DepartmentStats;
import com.college.analytics.model.Student;
import com.college.analytics.repository.StudentRepository;
import com.college.analytics.service.StudentService;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class Main {

    public static void main(String[] args) {
        StudentRepository repository = new StudentRepository();
        StudentService service = new StudentService(repository);

        // 1. Student Records
        System.out.println("=== 1. All Student Records ===");
        List<Student> allStudents = service.getAllStudents();
        allStudents.forEach(System.out::println);

        // 2. Filtered Results (> 75%)
        System.out.println("\n=== 2. Filtered Results (Above 75%) ===");
        List<Student> distinctionStudents = service.getStudentsAbovePercentage(75.0);
        distinctionStudents.forEach(System.out::println);

        // 3. Department-Wise Statistics & Grouping
        System.out.println("\n=== 3. Department-Wise Statistics ===");
        Map<String, DepartmentStats> deptStats = service.getDepartmentStatistics();
        deptStats.values().stream()
                .sorted(Comparator.comparing(DepartmentStats::department))
                .forEach(System.out::println);

        System.out.println("\n=== Students Grouped by Department ===");
        Map<String, List<Student>> groupedByDept = service.groupStudentsByDepartment();
        groupedByDept.forEach((dept, students) -> {
            System.out.println("Department: " + dept + " (" + students.size() + " students)");
            students.forEach(s -> System.out.println("  - " + s));
        });

        // 4. Toppers List & Sorted Students
        System.out.println("\n=== 4. Toppers List (Top 3) ===");
        List<Student> toppers = service.getTopStudents(3);
        toppers.forEach(System.out::println);

        System.out.println("\n=== Highest Scorer ===");
        service.getTopStudent().ifPresentOrElse(
                System.out::println,
                () -> System.out.println("No student records found.")
        );

        System.out.println("\n=== All Students Sorted by Total Marks (Descending) ===");
        service.getStudentsSortedByTotalMarks().forEach(System.out::println);

        // Optional lookup demo
        System.out.println("\n=== Optional Student Lookup ===");
        printStudentSearchResult(service.findStudentById(103), 103);
        printStudentSearchResult(service.findStudentById(999), 999);

        // 5. Async Performance Report (CompletableFuture)
        System.out.println("\n=== 5. Generating Async Performance Report ===");
        CompletableFuture<Void> reportFuture = service.generateDepartmentReportAsync()
                .thenAccept(report -> System.out.println("\n" + report));

        reportFuture.join();
    }

    private static void printStudentSearchResult(Optional<Student> studentOpt, int searchId) {
        String message = studentOpt
                .map(student -> "Found ID " + searchId + ": " + student)
                .orElse("Student record unavailable for ID: " + searchId);
        System.out.println(message);
    }
}
