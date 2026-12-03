# Assignment 2 — One-Page Technical Explanation

## 1. Architectural Overview
The project separates **immutable domain models** (`Student`, `Grade`, `EvaluationStats`), **analytics & search** (`StudentAnalyticsService`), **presentation** (`StudentReportGenerator`), and **orchestration** (`Assessment2App`). An unmodifiable `Map<String, Student>` index is built once at service construction (`O(n)`), enabling `O(1)` ID lookups without repeated linear scans.

---

## 2. Functional Interfaces Used

| Functional Interface | Signature | Where & Why It Is Used |
|---|---|---|
| **`Predicate<T>`** | `T -> boolean` | Filters passing students in `Collectors.filtering(student -> student.hasPassed(passingMarks), ...)`, filters blank IDs in `Optional.filter(key -> !key.isEmpty())`, and matches names in `findByNameIgnoreCase`. |
| **`Function<T, R>`** | `T -> R` | Transforms data across pipelines: `Function.identity()` and key normalization in `toUnmodifiableMap`, `Optional.map(...)` for null-safe ID normalization and lookup, and `Student -> String` formatting in `StudentReportGenerator`. |
| **`ToDoubleFunction<T>`** | `T -> double` | Method reference `Student::marks` passed to `Collectors.summarizingDouble` and `Comparator.comparingDouble`, extracting primitive `double` marks without autoboxing overhead. |
| **`BiFunction<R1, R2, R>`** | `(R1, R2) -> R` | Merger function in `Collectors.teeing(...)` that combines `passedCount` (`Long`) and `DoubleSummaryStatistics` into a single `EvaluationStats` record. |
| **`Supplier<T>`** | `() -> T` | Map factory `() -> new EnumMap<>(Grade.class)` inside `Collectors.groupingBy` so grade counts use compact array-backed storage. |
| **`Consumer<T>`** & **`Runnable`** | `T -> void` / `() -> void` | `idQueries.forEach(...)` and `Optional.ifPresentOrElse(consumer, emptyAction)` handle found vs. missing search results declaratively without `if (x == null)` checks. |

---

## 3. Stream Operations & Collectors Used

1. **Single-Pass Aggregation (`Collectors.teeing` + `Collectors.filtering` + `Collectors.summarizingDouble`)**
   - Instead of streaming the cohort three separate times (once for passed count, once for `max`, once for `average`), `calculateStats` runs **one single `O(n)` pass**:
     - Branch 1 (`Collectors.filtering` + `Collectors.counting`) counts students where `marks >= passingMarks`.
     - Branch 2 (`Collectors.summarizingDouble(Student::marks)`) computes `count`, `max`, and `average` using primitive `double` accumulators.
     - The `teeing` merger maps both results into `EvaluationStats`, guarding empty inputs (`summary.getCount() == 0 ? 0.0 : summary.getMax()`).

2. **Grouping & Indexing (`Collectors.groupingBy`, `Collectors.toUnmodifiableMap`)**
   - `gradeBreakdown()` groups by `Student::grade` into an `EnumMap<Grade, Long>`.
   - The constructor builds an unmodifiable lookup index `indexById` with `Collectors.toUnmodifiableMap`.

3. **Short-Circuiting Search (`filter` → `findFirst`)**
   - `findByNameIgnoreCase` uses `filter(...).findFirst()`, stopping immediately on the first match and returning `Optional<Student>`.

4. **Sorting & Report Formatting (`sorted` → `map` → `Collectors.joining`)**
   - `buildCohortReport` sorts students by marks descending (breaking ties alphabetically via `.thenComparing(Student::name)`), formats each row, and joins rows with `Collectors.joining("\n")` for interpolation into a **Java Text Block (`""" ... """`)**.

---

## 4. Modern Java (8–21) Features Summary
- **Java 8**: Streams, `Optional`, `java.util.function` interfaces, method references.
- **Java 9–12**: `Collectors.filtering`, `Optional.ifPresentOrElse`, `List.copyOf`, `Collectors.toUnmodifiableMap`, `Collectors.teeing`.
- **Java 14–16**: `switch` expressions (`Grade.fromMarks`), Text Blocks (`""" ... """`) + `.formatted(...)`, `record` types (`Student`, `EvaluationStats`).
