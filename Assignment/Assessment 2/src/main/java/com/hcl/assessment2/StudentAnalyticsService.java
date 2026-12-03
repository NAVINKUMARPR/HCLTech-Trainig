package com.hcl.assessment2;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Provides single-pass Stream analytics and Optional-based student search.
 */
public class StudentAnalyticsService {

    private final List<Student> students;
    private final Map<String, Student> indexById;

    public StudentAnalyticsService(Collection<Student> students) {
        Objects.requireNonNull(students, "students collection must not be null");
        this.students = List.copyOf(students);
        this.indexById = this.students.stream()
                .collect(Collectors.toUnmodifiableMap(
                        student -> normalizeKey(student.id()),
                        Function.identity()
                ));
    }

    public List<Student> getAllStudents() {
        return students;
    }

    /**
     * Computes passed count, highest mark, and average mark in a single Stream pass
     * using Collectors.teeing (Java 12+) and Collectors.filtering (Java 9+).
     */
    public EvaluationStats calculateStats(double passingMarks) {
        return students.stream().collect(Collectors.teeing(
                Collectors.filtering(student -> student.hasPassed(passingMarks), Collectors.counting()),
                Collectors.summarizingDouble(Student::marks),
                (passedCount, summary) -> new EvaluationStats(
                        summary.getCount(),
                        passedCount,
                        summary.getCount() == 0 ? 0.0 : summary.getMax(),
                        summary.getAverage()
                )
        ));
    }

    /**
     * Null-safe O(1) lookup by student ID returning Optional.
     */
    public Optional<Student> findById(String id) {
        return Optional.ofNullable(id)
                .map(StudentAnalyticsService::normalizeKey)
                .filter(key -> !key.isEmpty())
                .map(indexById::get);
    }

    /**
     * Case-insensitive stream lookup by student name returning Optional.
     */
    public Optional<Student> findByNameIgnoreCase(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        String target = name.trim();
        return students.stream()
                .filter(student -> student.name().equalsIgnoreCase(target))
                .findFirst();
    }

    /**
     * Aggregates student counts per Grade using an EnumMap for compact storage.
     */
    public Map<Grade, Long> gradeBreakdown() {
        return students.stream()
                .collect(Collectors.groupingBy(
                        Student::grade,
                        () -> new EnumMap<>(Grade.class),
                        Collectors.counting()
                ));
    }

    private static String normalizeKey(String value) {
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
