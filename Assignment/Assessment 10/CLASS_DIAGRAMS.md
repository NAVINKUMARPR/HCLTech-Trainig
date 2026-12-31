# Assessment 10 — Class Diagrams (Before vs After Refactoring)

---

## 1. BEFORE — Single Responsibility Violation (`LegacyOrderProcessor`)

```mermaid
classDiagram
    class LegacyOrderProcessor {
        -Map~String, BigDecimal~ databaseTable
        +processOrder(orderId, customerEmail, amount)
        %% 1. Validates input
        %% 2. Writes to DB Map/SQL
        %% 3. Sends SMTP email
    }
```

**Problem**: `LegacyOrderProcessor` mixes **validation**, **database persistence**, and **email delivery** in one class (3 unrelated reasons to change) and hardcodes its concrete storage and SMTP logic.

---

## 2. AFTER — SRP + Strategy + Constructor Injection (DIP)

```mermaid
classDiagram
    class OrderService {
        -OrderValidator validator
        -DiscountStrategy discountStrategy
        -OrderRepository orderRepository
        -NotificationSender notificationSender
        +OrderService(validator, discountStrategy, orderRepository, notificationSender)
        +placeOrder(OrderRequest) OrderReceipt
    }

    class OrderValidator {
        +validate(OrderRequest) void
    }

    class DiscountStrategy {
        <<interface>>
        +calculateDiscount(OrderRequest) BigDecimal
        +strategyName() String
    }

    class NoDiscountStrategy {
        +calculateDiscount(OrderRequest) BigDecimal
        +strategyName() String
    }

    class PercentageDiscountStrategy {
        +calculateDiscount(OrderRequest) BigDecimal
        +strategyName() String
    }

    class BulkOrderDiscountStrategy {
        +calculateDiscount(OrderRequest) BigDecimal
        +strategyName() String
    }

    class OrderRepository {
        <<interface>>
        +save(OrderReceipt) void
        +findByOrderId(String) Optional~OrderReceipt~
    }

    class InMemoryOrderRepository {
        -Map~String, OrderReceipt~ store
        +save(OrderReceipt) void
        +findByOrderId(String) Optional~OrderReceipt~
    }

    class NotificationSender {
        <<interface>>
        +sendOrderConfirmation(OrderReceipt) void
    }

    class EmailNotificationSender {
        +sendOrderConfirmation(OrderReceipt) void
    }

    OrderService --> OrderValidator : validates with
    OrderService --> DiscountStrategy : injects via constructor
    OrderService --> OrderRepository : injects via constructor
    OrderService --> NotificationSender : injects via constructor

    DiscountStrategy <|.. NoDiscountStrategy
    DiscountStrategy <|.. PercentageDiscountStrategy
    DiscountStrategy <|.. BulkOrderDiscountStrategy
    OrderRepository <|.. InMemoryOrderRepository
    NotificationSender <|.. EmailNotificationSender
```
