package com.college.analytics.service;

import com.college.analytics.model.DepartmentStats;
import com.college.analytics.model.Student;
import com.college.analytics.repository.StudentRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> getAllStudents() {
        return repository.getAllStudents();
    }

    public void displayAllStudents() {
        repository.getAllStudents().forEach(System.out::println);
    }

    public List<Student> filterStudents(Predicate<Student> condition) {
        return repository.getAllStudents().stream()
                .filter(condition)
                .collect(Collectors.toUnmodifiableList());
    }

    public List<Student> getStudentsAbovePercentage(double threshold) {
        Predicate<Student> aboveThreshold = student -> student.getPercentage() > threshold;
        return filterStudents(aboveThreshold);
    }

    public double getAverageTotalMarks() {
        return repository.getAllStudents().stream()
                .mapToDouble(Student::getTotalMarks)
                .average()
                .orElse(0.0);
    }

    public double getAveragePercentage() {
        return repository.getAllStudents().stream()
                .mapToDouble(Student::getPercentage)
                .average()
                .orElse(0.0);
    }

    public Optional<Student> getTopStudent() {
        return repository.getAllStudents().stream()
                .max(Comparator.comparingInt(Student::getTotalMarks));
    }

    public List<Student> getStudentsSortedByTotalMarks() {
        return repository.getAllStudents().stream()
                .sorted(Comparator.comparingInt(Student::getTotalMarks)
                        .reversed()
                        .thenComparing(Student::getStudentName))
                .collect(Collectors.toUnmodifiableList());
    }

    public List<Student> getTopStudents(int limit) {
        return getStudentsSortedByTotalMarks().stream()
                .limit(limit)
                .collect(Collectors.toUnmodifiableList());
    }

    public Map<String, List<Student>> groupStudentsByDepartment() {
        return repository.getAllStudents().stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.groupingBy(
                                Student::getDepartment,
                                Collectors.toUnmodifiableList()
                        ),
                        Map::copyOf
                ));
    }

    public Map<String, DepartmentStats> getDepartmentStatistics() {
        return groupStudentsByDepartment().entrySet().stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> buildDepartmentStats(entry.getKey(), entry.getValue())
                        ),
                        Map::copyOf
                ));
    }

    public Optional<Student> findStudentById(int studentId) {
        return repository.findById(studentId);
    }

    public String generateDepartmentReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== Department-Wise Performance Report ===\n");
        report.append(String.format("Overall Average Total Marks: %.2f | Overall Average %%: %.2f%%%n",
                getAverageTotalMarks(), getAveragePercentage()));
        report.append("---------------------------------------------------------------------------------------------------\n");

        getDepartmentStatistics().values().stream()
                .sorted(Comparator.comparing(DepartmentStats::department))
                .forEach(stats -> report.append(stats).append(System.lineSeparator()));

        return report.toString();
    }

    public CompletableFuture<String> generateDepartmentReportAsync() {
        return CompletableFuture.supplyAsync(this::generateDepartmentReport);
    }

    private DepartmentStats buildDepartmentStats(String department, List<Student> deptStudents) {
        double avgMarks = deptStudents.stream()
                .mapToDouble(Student::getTotalMarks)
                .average()
                .orElse(0.0);

        double avgPercentage = deptStudents.stream()
                .mapToDouble(Student::getPercentage)
                .average()
                .orElse(0.0);

        long above75Count = deptStudents.stream()
                .filter(student -> student.getPercentage() > 75.0)
                .count();

        Student topper = deptStudents.stream()
                .max(Comparator.comparingInt(Student::getTotalMarks))
                .orElse(null);

        return new DepartmentStats(
                department,
                deptStudents.size(),
                avgMarks,
                avgPercentage,
                above75Count,
                topper
        );
    }
}
