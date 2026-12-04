# Assessment 4 — Debugging Report

## Part A: Logical Defect Investigation (Breakpoints & Variable Inspection)

### 1. Defect Description
In `InvoiceCalculator.calculateTotalAfterDiscount(List<OrderItem> items, String couponCode)`, the discount calculation originally divided an `int` percentage by an `int` literal `100`:

```java
// Buggy code (line 44 of InvoiceCalculator.java)
int discountPercent = resolveDiscountPercent(couponCode);
double discountAmount = subtotal * (discountPercent / 100);
return subtotal - discountAmount;
```

Because both `discountPercent` (`10` or `20`) and `100` are `int` values, Java performed integer division (`10 / 100 == 0`), causing `discountAmount` to evaluate to `0.0` with no compiler warning and no runtime exception.

### 2. Evidence from Automated Tests (`mvn test` Before Fix)
Running `mvn test` caught two failures while the other three tests passed:
```text
[ERROR] Failures:
[ERROR]   InvoiceCalculatorTest.appliesTenPercentDiscountForSave10Coupon:25 expected: <900.0> but was: <1000.0>
[ERROR]   InvoiceCalculatorTest.appliesTwentyPercentDiscountForSave20Coupon:35 expected: <1600.0> but was: <2000.0>
[INFO] Tests run: 5, Failures: 2, Errors: 0, Skipped: 0
```

### 3. Breakpoint & Variable Inspection (`jdb` / IDE Debugger)
A breakpoint was placed at `InvoiceCalculator.java:44` (equivalent to clicking the editor gutter in IntelliJ IDEA / VS Code and launching in Debug mode):

```text
> stop at com.hcl.assessment4.InvoiceCalculator:44
> run
Breakpoint hit: "thread=main", com.hcl.assessment4.InvoiceCalculator.calculateTotalAfterDiscount(), line=44 bci=13

main[1] where
  [1] com.hcl.assessment4.InvoiceCalculator.calculateTotalAfterDiscount (InvoiceCalculator.java:44)
  [2] com.hcl.assessment4.Assessment4App.main (Assessment4App.java:20)

main[1] locals
Method arguments:
items = instance of java.util.ImmutableCollections$List12(id=822)
couponCode = "  save10  "
Local variables:
subtotal = 2500.0
discountPercent = 10

main[1] eval discountPercent / 100
 discountPercent / 100 = 0
main[1] eval discountPercent / 100.0
 discountPercent / 100.0 = 0.1

main[1] step
Step completed: "thread=main", com.hcl.assessment4.InvoiceCalculator.calculateTotalAfterDiscount(), line=45 bci=23
main[1] locals
Local variables:
subtotal = 2500.0
discountPercent = 10
discountAmount = 0.0
```

**Diagnosis**: `subtotal` (`2500.0`) and `discountPercent` (`10`) were both correct, proving `calculateSubtotal` and `resolveDiscountPercent` worked properly. Stepping across line 44 revealed `discountAmount = 0.0` because `discountPercent / 100` evaluated to `0`.

### 4. Correction & Post-Fix Verification
Changed the divisor from integer `100` to floating-point `100.0`:

```java
double discountAmount = subtotal * (discountPercent / 100.0);
```

Re-verifying at line 45 in `jdb` confirmed `discountAmount = 250.0` and `Payable Total : 2250.00`, and `mvn test` passed all 5 tests (`Tests run: 5, Failures: 0, Errors: 0, Skipped: 0`).

---

## Part B: Stack Trace Inspection

### 1. Captured Stack Trace (`StackTraceDemo`)
Running `com.hcl.assessment4.StackTraceDemo` with CSV input `"sku-102,Wireless Mouse"` produced:

```text
Exception in thread "main" java.lang.ArrayIndexOutOfBoundsException: Index 2 out of bounds for length 2
	at com.hcl.assessment4.StackTraceDemo.parseOrderLine(StackTraceDemo.java:32)
	at com.hcl.assessment4.StackTraceDemo.loadOrderBatch(StackTraceDemo.java:23)
	at com.hcl.assessment4.StackTraceDemo.main(StackTraceDemo.java:17)
```

### 2. Analysis
| Item | Finding |
|---|---|
| **Exception Type** | `java.lang.ArrayIndexOutOfBoundsException` (`Index 2 out of bounds for length 2`) |
| **Likely Source** | `StackTraceDemo.parseOrderLine` at `StackTraceDemo.java:32`, which reads `parts[2]` (`price`) unconditionally after `rawLine.split(",")`. When the second CSV line `"sku-102,Wireless Mouse"` contained only 2 comma-separated tokens, `parts.length` was `2` (valid indices `0` and `1`), so accessing `parts[2]` threw the exception. |
| **Call Chain Context** | `main` (`line 17`) passed the batch to `loadOrderBatch` (`line 23`), which iterated through lines and failed on the second element inside `parseOrderLine` (`line 32`). |
| **Next Debugging Steps** | 1. Set an exception breakpoint on `ArrayIndexOutOfBoundsException` or a conditional line breakpoint at `StackTraceDemo.java:30` with condition `parts.length < 4`.<br>2. Inspect `rawLine` and `parts` in the debugger to verify which batch row is malformed.<br>3. Add explicit length validation (`Validate.isTrue(parts.length == 4, "Malformed CSV row: " + rawLine)`) and add a JUnit test asserting `IllegalArgumentException` for incomplete rows. |
