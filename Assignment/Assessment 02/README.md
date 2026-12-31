# Assignment 2: Modern Java (8–21) Student Analytics

## 📌 Requirements Covered
1. **Single-Pass Stream Pipeline**: Uses `Collectors.teeing`, `Collectors.filtering`, and `Collectors.summarizingDouble` to compute passed count, highest mark, and average mark in **one stream pass**.
2. **`Optional` Safe Student Search**: Null-safe `O(1)` ID lookup (`findById`) and short-circuiting name lookup (`findByNameIgnoreCase`) returning `Optional<Student>`, consumed via `.map().orElse()` and `.ifPresentOrElse()`.
3. **Text-Block Report & `switch` Expression**: Maps marks to `Grade` enum via an exhaustive Java `switch` expression (`Grade.fromMarks`) and builds the report using a Java Text Block (`""" ... """`).

---

## 📁 Submission Deliverables

```text
Assignment/Assessment 02/
├── pom.xml
├── README.md
├── EXPLANATION.md          # One-page explanation of functional interfaces & stream operations
├── SAMPLE_OUTPUT.txt       # Captured console output from mvn execution
└── src/main/java/com/hcl/assessment2/
    ├── Grade.java                    # Enum + switch-expression grade mapper
    ├── Student.java                  # Validated immutable record
    ├── EvaluationStats.java          # Summary metrics record
    ├── StudentAnalyticsService.java  # Single-pass Stream stats + Optional search + EnumMap grouping
    ├── StudentReportGenerator.java   # Text-block report & Optional search formatter
    └── Assessment2App.java           # Main demo runner
```

---

## 🛠️ Build & Run

From `Assignment/Assessment 02`:

```powershell
mvn clean compile exec:java
```
