package com.hcl.assessment1;

import java.util.Collection;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Stateless functional pipeline for filtering, transforming, and consuming Student records.
 * Uses a single-pass Stream pipeline with {@code forEach} so no intermediate collections are allocated.
 */
public final class StudentProcessor {

    private StudentProcessor() {
    }

    /**
     * Filters students with {@code predicate}, maps each match with {@code formatter},
     * and passes every result to {@code consumer}.
     *
     * @return count of matching students processed
     */
    public static <R> long process(
            Collection<Student> students,
            Predicate<Student> predicate,
            Function<Student, R> formatter,
            Consumer<R> consumer) {

        return runPipeline(students, predicate, null, formatter, consumer);
    }

    /**
     * Filters, sorts by {@code sortOrder}, formats, and consumes matching students.
     * Filters before sorting to minimize comparison work.
     *
     * @return count of matching students processed
     */
    public static <R> long processSorted(
            Collection<Student> students,
            Predicate<Student> predicate,
            Comparator<Student> sortOrder,
            Function<Student, R> formatter,
            Consumer<R> consumer) {

        Objects.requireNonNull(sortOrder, "sortOrder must not be null");
        return runPipeline(students, predicate, sortOrder, formatter, consumer);
    }

    private static <R> long runPipeline(
            Collection<Student> students,
            Predicate<Student> predicate,
            Comparator<Student> sortOrder,
            Function<Student, R> formatter,
            Consumer<R> consumer) {

        Objects.requireNonNull(students, "students collection must not be null");
        Objects.requireNonNull(predicate, "predicate must not be null");
        Objects.requireNonNull(formatter, "formatter must not be null");
        Objects.requireNonNull(consumer, "consumer must not be null");

        Stream<Student> stream = students.stream().filter(predicate);
        if (sortOrder != null) {
            stream = stream.sorted(sortOrder);
        }

        long[] processedCount = {0L};
        stream.map(formatter)
                .forEach(result -> {
                    consumer.accept(result);
                    processedCount[0]++;
                });
        return processedCount[0];
    }

    /** Reusable Predicate factory for minimum passing marks. */
    public static Predicate<Student> scoredAtLeast(double minMarks) {
        return student -> student.marks() >= minMarks;
    }

    /** Reusable Function converting a Student into a clean, aligned display row. */
    public static Function<Student, String> toDisplayRow() {
        return student -> String.format(
                "%-8s | %-16s | Marks: %5.1f | Grade: %-2s",
                student.id(),
                student.name(),
                student.marks(),
                student.grade()
        );
    }
}
