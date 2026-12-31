# Assessment 10 — Design Rationale (SOLID & Design Patterns)

---

## 1. Single Responsibility Principle (SRP) Refactoring

### What Was Wrong with `LegacyOrderProcessor`
`LegacyOrderProcessor.processOrder(...)` handled three separate concerns inside one method:
1. **Validation**: Checking blank IDs, valid email format, and positive order amounts.
2. **Persistence**: Storing order totals in a `HashMap` (representing SQL/DB logic).
3. **Notification**: Formatting and sending SMTP email messages.

Because all three lived in one class, a change to email formatting, DB storage, or validation rules forced edits to the exact same class, increasing merge conflicts and making unit testing impossible without triggering DB + email side effects.

### Refactored Design
- `OrderValidator`: Only validates `OrderRequest`.
- `OrderRepository` / `InMemoryOrderRepository`: Only handles persistence.
- `NotificationSender` / `EmailNotificationSender`: Only handles notifications.
- `OrderService`: Coordinates the workflow using **constructor injection** of abstractions (`DiscountStrategy`, `OrderRepository`, `NotificationSender`), honoring both **SRP** and **Dependency Inversion (DIP)**.

---

## 2. Strategy Pattern & Constructor Injection
- `DiscountStrategy` defines `calculateDiscount(OrderRequest)` and `strategyName()`.
- Three interchangeable implementations exist: `NoDiscountStrategy`, `PercentageDiscountStrategy` (flat 10%), and `BulkOrderDiscountStrategy` (15% for >= 5000, else 5%).
- `OrderService` depends only on `DiscountStrategy` via its constructor, so switching pricing rules requires **zero changes** to `OrderService` (**Open/Closed Principle**).

---

## 3. Appropriate Use Cases for 4 Core Patterns

| Pattern | Real-World Use Case | Why It Fits |
|---|---|---|
| **Factory** | Selecting a `PaymentGateway` (`Razorpay`, `Stripe`, `UPI`) or `NotificationSender` at runtime from a config/request type (`PaymentGatewayFactory.of("UPI")`). | Centralizes conditional object creation (`switch`/map) so callers don't scatter `if/else` + `new ...` everywhere. |
| **Adapter** | Wrapping a legacy third-party SMS/payment SDK (`LegacySmsClient.dispatch(phone, bytes)`) behind our clean `NotificationSender.sendOrderConfirmation(OrderReceipt)` interface. | Translates an incompatible external API into the interface our domain expects without modifying vendor code. |
| **Repository** | `OrderRepository` (or Spring Data `BookRepository`) hiding whether records live in MySQL/JPA, Redis, or an in-memory `ConcurrentHashMap`. | Keeps domain services free of SQL/ORM details and makes services trivial to test with in-memory fakes or Mockito mocks. |
| **Builder** | Constructing an immutable `HttpRequest`, `SearchFilter`, or `OrderReportConfig` that has 6+ optional parameters (pagination, date range, sort, currency, flags). | Avoids telescoping constructors (`new Report(a, b, null, null, true, null)`) and guarantees valid immutable objects at `.build()`. |

---

## 4. Why Unnecessary Patterns Hurt Maintainability

Introducing a design pattern without a concrete problem (violating **YAGNI** / **KISS**) makes a codebase **harder** to maintain:
1. **Explosion of Indirection & Files**: Adding an interface, factory, builder, and adapter for a single 10-line helper forces developers to jump across 5 files just to trace one call.
2. **Harder Onboarding & Debugging**: Stack traces become noisy with wrappers and pass-through delegations that add zero behavioral flexibility.
3. **Wrong Abstractions**: Guessing future variations upfront often locks the codebase into an awkward interface that still has to be rewritten when real requirements arrive.
4. **Rule of Thumb**: Start simple (a clear class or method); introduce a pattern only when **actual variation, coupling pain, or testability needs** justify the extra abstraction.
