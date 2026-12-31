# Assessment 10 — SOLID and Design Patterns

## 📌 Summary
Demonstrates SOLID principles and practical Design Patterns in Java 21:
1. **SRP Refactoring**: `LegacyOrderProcessor` (validation + DB + email in one class) refactored into `OrderValidator`, `OrderRepository`, `NotificationSender`, `DiscountStrategy`, and `OrderService`.
2. **Strategy Pattern**: `DiscountStrategy` interface with `NoDiscountStrategy`, `PercentageDiscountStrategy`, and `BulkOrderDiscountStrategy`.
3. **Constructor Injection (DIP)**: `OrderService` depends only on abstractions injected through its constructor.
4. **Pattern Use Cases & Over-Engineering Critique**: Documented in [DESIGN_RATIONALE.md](./DESIGN_RATIONALE.md) with diagrams in [CLASS_DIAGRAMS.md](./CLASS_DIAGRAMS.md).

---

## 📁 Files

```text
Assignment/Assessment 10/
├── pom.xml
├── README.md
├── CLASS_DIAGRAMS.md                                  # Before & After Mermaid class diagrams
├── DESIGN_RATIONALE.md                                # SRP, Factory/Adapter/Repo/Builder & YAGNI critique
└── src/
    ├── main/java/com/hcl/solid/
    │   ├── SolidPatternsApp.java                      # Runnable demo switching strategies
    │   ├── before/LegacyOrderProcessor.java           # Flawed pre-refactor class (SRP violation)
    │   ├── model/
    │   │   ├── OrderRequest.java
    │   │   └── OrderReceipt.java
    │   ├── validation/OrderValidator.java
    │   ├── strategy/
    │   │   ├── DiscountStrategy.java
    │   │   ├── NoDiscountStrategy.java
    │   │   ├── PercentageDiscountStrategy.java
    │   │   └── BulkOrderDiscountStrategy.java
    │   ├── repository/
    │   │   ├── OrderRepository.java
    │   │   └── InMemoryOrderRepository.java
    │   ├── notification/
    │   │   ├── NotificationSender.java
    │   │   └── EmailNotificationSender.java
    │   └── service/OrderService.java
    └── test/java/com/hcl/solid/
        └── OrderServiceSolidTest.java                 # JUnit 5 tests for SRP & Strategy swapping
```

---

## 🛠️ How to Run & Test

```powershell
cd "D:\HCLTech\Assignment\Assessment 10"
mvn test exec:java
```
