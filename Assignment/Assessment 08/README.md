# Assessment 8 — Backend Testing and Code Quality

## 📌 Overview
Implements and tests a **Student Grade & Record Service** (`Spring Boot 3.4.5`, Java 21, H2) with:
1. **JUnit 5 Unit Tests** ([GradeCalculatorTest.java](./src/test/java/com/hcl/assessment/service/GradeCalculatorTest.java))
2. **Parameterized Boundary Tests** (`0, 49, 50, 74, 75, 100` + out-of-range `-1, -50, 101, 200`)
3. **Mockito Repository Mocking** ([StudentServiceMockitoTest.java](./src/test/java/com/hcl/assessment/service/StudentServiceMockitoTest.java))
4. **MockMvc Integration Tests** ([StudentControllerIntegrationTest.java](./src/test/java/com/hcl/assessment/controller/StudentControllerIntegrationTest.java))
5. **JaCoCo Code Coverage Report** (`reports/jacoco/index.html`, `reports/jacoco/jacoco.csv`)
6. **Checkstyle Static Analysis Scan** (`reports/checkstyle/checkstyle-result.xml`) & severity-classified summary ([DEFECT_AND_QUALITY_SUMMARY.md](./DEFECT_AND_QUALITY_SUMMARY.md))

---

## 📁 Project & Submission Structure

```text
Assignment/Assessment 08/
├── pom.xml
├── README.md
├── DEFECT_AND_QUALITY_SUMMARY.md          # Coverage analysis + severity-classified findings
├── reports/
│   ├── surefire/                          # JUnit 5 XML & TXT test reports
│   ├── jacoco/                            # JaCoCo HTML, CSV, XML coverage reports
│   └── checkstyle/checkstyle-result.xml   # Checkstyle scan output
└── src/
    ├── main/java/com/hcl/assessment/
    │   ├── StudentGradeApplication.java
    │   ├── entity/Student.java
    │   ├── repository/StudentRepository.java
    │   ├── dto/StudentDtos.java
    │   ├── service/
    │   │   ├── GradeCalculator.java
    │   │   └── StudentService.java
    │   ├── controller/StudentController.java
    │   └── exception/
    │       ├── StudentNotFoundException.java
    │       ├── DuplicateRollNumberException.java
    │       └── GlobalExceptionHandler.java
    └── test/java/com/hcl/assessment/
        ├── service/
        │   ├── GradeCalculatorTest.java
        │   └── StudentServiceMockitoTest.java
        └── controller/
            └── StudentControllerIntegrationTest.java
```

---

## 🛠️ How to Run Tests, Coverage & Quality Scan

```powershell
cd "D:\HCLTech\Assignment\Assessment 08"
mvn clean test checkstyle:checkstyle
```

- **Test Reports**: `target/surefire-reports/` (exported to `reports/surefire/`)
- **Coverage Report**: `target/site/jacoco/index.html` (exported to `reports/jacoco/`)
- **Checkstyle Report**: `target/checkstyle-result.xml` (exported to `reports/checkstyle/`)
