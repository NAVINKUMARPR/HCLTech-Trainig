# Lab Exercise — Dependency, Breakpoint Debugging & Stack Trace

## 1. Dependency Added to `pom.xml` & Its Purpose
In `pom.xml`, two dependencies are declared:
- **`org.apache.commons:commons-lang3:3.14.0`** (`compile` scope): Used in `UserProfileFormatter.java` (`StringUtils.isBlank`, `StringUtils.normalizeSpace`, `StringUtils.capitalize`) to clean and format user display names safely without writing repetitive null/whitespace checks.
- **`org.junit.jupiter:junit-jupiter:5.10.3`** (`test` scope): Provides JUnit 5 annotations and assertions (`@Test`, `assertEquals`) executed by `mvn test`.

---

## 2. Failing Unit Test & Breakpoint Debugging

### Failing Test (`LabExerciseTest.calculatesPercentageAccurately`)
Initially, `GradeEvaluator.calculatePercentage(45, 50)` used integer division:
```java
double percentage = (obtained / total) * 100;
```
Running `mvn test` failed with:
```text
[ERROR] LabExerciseTest.calculatesPercentageAccurately:19 expected: <90.0> but was: <0.0>
[ERROR] Tests run: 3, Failures: 1, Errors: 0, Skipped: 0
```

### Breakpoint & Variable Inspection (`jdb`)
Setting a breakpoint at `GradeEvaluator.java:13` revealed why `percentage` became `0.0`:
```text
> stop at com.hcl.lab.GradeEvaluator:13
> run
Breakpoint hit: "thread=main", com.hcl.lab.GradeEvaluator.calculatePercentage(), line=13 bci=14

main[1] locals
Method arguments:
obtained = 45
total = 50

main[1] eval obtained / total
 obtained / total = 0

main[1] step
Step completed: "thread=main", com.hcl.lab.GradeEvaluator.calculatePercentage(), line=14 bci=22
main[1] locals
Local variables:
percentage = 0.0
```
Because both `obtained` (`45`) and `total` (`50`) are `int`, `45 / 50` truncated to `0` before multiplying by `100`.

### Fix & Verification
Changed line 13 in `GradeEvaluator.java` to use floating-point arithmetic:
```java
double percentage = (obtained * 100.0) / total;
```
Re-checking in `jdb` at line 14 showed `percentage = 90.0`, and `mvn clean test` passed all 3 tests:
```text
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 3. Finding the First Application-Level Line in a Supplied Stack Trace

Given the supplied stack trace in `LabApp.SUPPLIED_STACK_TRACE`:
```text
Exception in thread "main" java.lang.NumberFormatException: For input string: "abc"
	at java.base/java.lang.NumberFormatException.forInputString(NumberFormatException.java:67)
	at java.base/java.lang.Integer.parseInt(Integer.java:662)
	at java.base/java.lang.Integer.parseInt(Integer.java:778)
	at com.hcl.lab.StudentScoreParser.parseScore(StudentScoreParser.java:24)
	at com.hcl.lab.ScoreService.loadBatch(ScoreService.java:15)
	at com.hcl.lab.LabApp.main(LabApp.java:12)
```
- The top 3 frames (`java.base/java.lang.*`) are internal JDK library methods.
- **First application-level line** (first frame under our package `com.hcl.lab.*`):
  ```text
  at com.hcl.lab.StudentScoreParser.parseScore(StudentScoreParser.java:24)
  ```
- This is also extracted programmatically by `StackTraceInspector.findFirstAppLine(...)` and verified in `LabExerciseTest`.

---

## Run & Test
From `Exercise/Lab_excerise`:
```powershell
mvn clean test
mvn exec:java -q
```
