# Assessment 4 — Maven, IDE, and Debugging

## 1. Assignment Details
- **Assignment Number**: Assessment 4 — Maven, IDE, and Debugging
- **Project**: Order Invoice & Discount Calculator (`com.hcl.assessment:order-invoice-debugger:1.0.0`)
- **Java / Maven Target**: Java 21, Apache Maven (`maven-compiler-plugin` 3.13.0, `maven-surefire-plugin` 3.5.4, `maven-jar-plugin` 3.5.0)

## 2. Student Details
- **Name**: NAVINKUMARPR
- **Email**: navinkumarpr1984@gmail.com
- **Repository**: [HCLTech-Trainig](https://github.com/NAVINKUMARPR/HCLTech-Trainig)

---

## 3. Problem Statement
Build a Java application using Maven's standard directory layout, integrate an external dependency with justification, execute the Maven build lifecycle (`compile`, `test`, `package`), diagnose and fix a logical defect using debugger breakpoints and variable inspection, and analyze a runtime stack trace to identify the exception type, root source, and next debugging steps.

---

## 4. Approach
1. **Standard Maven Structure**: Organized production code under `src/main/java/com/hcl/assessment4/` and JUnit 5 tests under `src/test/java/com/hcl/assessment4/` with `pom.xml` at the project root.
2. **External Dependencies & Why Required**:
   - **`org.apache.commons:commons-lang3:3.14.0` (`compile` scope)**: Required to perform null-safe string sanitization (`StringUtils.trimToEmpty`, `StringUtils.upperCase`, `StringUtils.normalizeSpace`, `StringUtils.isNotBlank`) and concise defensive precondition checks (`Validate.notNull`, `Validate.isTrue`) in `OrderItem` and `InvoiceCalculator`. Without it, every model and service method would need repetitive manual `null`/whitespace checks.
   - **`org.junit.jupiter:junit-jupiter:5.10.3` (`test` scope)**: Required to write and execute automated unit tests during the Maven `test` and `package` phases via `maven-surefire-plugin`.
3. **Debugging Methodology**:
   - Introduced a realistic logical defect (integer division `discountPercent / 100` instead of `discountPercent / 100.0`) in `InvoiceCalculator.calculateTotalAfterDiscount`.
   - Confirmed the regression via `mvn test`, set a breakpoint using `jdb` (`stop at com.hcl.assessment4.InvoiceCalculator:44`), inspected local variables (`locals`, `eval`), corrected the defect, and re-verified with `jdb` and `mvn test`.
   - Executed `StackTraceDemo` on a malformed CSV row to capture a genuine multi-frame `ArrayIndexOutOfBoundsException` stack trace and documented the root cause and next steps.

---

## 5. Implementation

```text
Assignment/Assessment 04/
├── pom.xml                                                 # Maven coordinates, plugins, and dependencies
├── README.md                                               # Structured submission overview
├── DEBUGGING_REPORT.md                                     # Breakpoint inspection & stack trace report
├── TEST_AND_MAVEN_OUTPUT.txt                               # Full Maven & jdb command outputs
└── src/
    ├── main/java/com/hcl/assessment4/
    │   ├── OrderItem.java                                  # Validated record using Commons Lang3
    │   ├── InvoiceCalculator.java                          # Subtotal, coupon lookup, and net total logic
    │   ├── StackTraceDemo.java                             # Reproducible stack trace case (Req 5)
    │   └── Assessment4App.java                             # Console entry point
    └── test/java/com/hcl/assessment4/
        └── InvoiceCalculatorTest.java                      # 5 JUnit 5 unit tests
```

---

## 6. Output & Test Evidence
- **`mvn clean compile`**: `BUILD SUCCESS` — 4 main Java classes compiled with debug symbols (`-g`) to `target/classes`.
- **`mvn test`**: `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`).
- **`mvn package`**: `BUILD SUCCESS` — packaged `target/order-invoice-debugger-1.0.0.jar` (`7,800` bytes).
- **`mvn exec:java -q`**:
  ```text
  === Order Invoice Summary ===
  SKU-101  | Mechanical Keyboard    | Qty: 1 | Line Total: 1500.00
  SKU-102  | Wireless Mouse         | Qty: 2 | Line Total: 1000.00
  Subtotal          : 2500.00
  Coupon (SAVE10)   : 10%
  Payable Total     : 2250.00
  ```
- Detailed logs and debugger outputs are recorded in [TEST_AND_MAVEN_OUTPUT.txt](TEST_AND_MAVEN_OUTPUT.txt) and [DEBUGGING_REPORT.md](DEBUGGING_REPORT.md).

---

## 7. Learning Reflection
- **Maven Lifecycle Discipline**: Using `compile`, `test`, and `package` ensures code compiles with debug metadata, passes automated regression checks before packaging, and resolves external libraries reproducibly from `pom.xml`.
- **Silent Logical Defects vs. Runtime Exceptions**: Integer truncation (`10 / 100 == 0`) produces no exception and exits with status `0`; combining unit tests with debugger breakpoints (`locals` and expression evaluation) exposes the exact intermediate state immediately.
- **Top-Down Stack Trace Reading**: Reading the top application frame first (`StackTraceDemo.parseOrderLine:32`) pinpoints where bad input entered, while lower frames show the caller context needed to design clean validation.
