# Day 15: Subscription Calculator (`java.time` & `Optional`)

## 📌 Summary
A simple Java Subscription Calculator demonstrating the modern **`java.time` API** and **`Optional` refactoring**:
- **Expiry Date & Grace Period**: Compute `expiryDate = startDate.plusDays(durationDays)` and `graceEndDate = expiryDate.plusDays(graceDays)`.
- **Days Remaining**: `ChronoUnit.DAYS.between(today, expiryDate)` (positive = days left, `0` = expires today, negative = past expiry).
- **Status Check**: `ACTIVE`, `IN_GRACE_PERIOD`, or `EXPIRED`.
- **IST ↔ UTC Conversions**: Convert between `ZoneId.of("Asia/Kolkata")` and `ZoneId.of("UTC")` using `ZonedDateTime.withZoneSameInstant(...)`.
- **`Optional` + Custom Exception**: Refactored null-heavy lookup (`return null` / `if (sub == null)`) into `Optional<Subscription>` with `.orElseThrow(() -> new SubscriptionNotFoundException(id))`.

---

## 📁 Project Structure

```text
DailyTask/Day15/
├── pom.xml
├── README.md
└── src/main/java/com/hcl/subscription/
    ├── Subscription.java                    # Record + Status enum
    ├── SubscriptionCalculator.java          # Expiry, days left, grace period, IST/UTC conversion
    ├── SubscriptionNotFoundException.java   # Custom RuntimeException
    ├── SubscriptionService.java             # Optional-based lookup service
    └── SubscriptionApp.java                 # Console demo runner
```

---

## 🧠 Quick Revision Cheat Sheet

### 1. `java.time` Essentials
| Task | Code | Notes |
|---|---|---|
| **Add days** | `startDate.plusDays(durationDays)` | `LocalDate` is immutable; returns a new instance |
| **Days between dates** | `ChronoUnit.DAYS.between(today, expiryDate)` | Negative when `today` is after `expiryDate` |
| **Compare dates** | `!today.isAfter(expiryDate)` | Cleaner than `<=` on dates (`<=` is inclusive) |
| **IST → UTC** | `ZonedDateTime.of(ldt, IST_ZONE).withZoneSameInstant(UTC_ZONE)` | Preserves the exact instant in time, changes zone |
| **UTC → IST** | `utcZoned.withZoneSameInstant(IST_ZONE)` | IST is `UTC+05:30` (`Asia/Kolkata`) |

### 2. Null-Heavy Lookup vs `Optional` Refactor

**Before (null-heavy):**
```java
Subscription sub = service.findById(id); // might return null
if (sub == null) {
    throw new SubscriptionNotFoundException(id);
}
```

**After (`Optional` + `orElseThrow`):**
```java
public Optional<Subscription> findById(String id) {
    if (id == null || id.isBlank()) return Optional.empty();
    return Optional.ofNullable(store.get(id));
}

public Subscription getByIdOrThrow(String id) {
    return findById(id)
            .orElseThrow(() -> new SubscriptionNotFoundException(id));
}
```

- Use `Optional.ofNullable(x)` when a map/DB lookup may return `null`.
- Use `.map(...).orElse(defaultValue)` for safe fallback values.
- Use `.orElseThrow(() -> new CustomException(...))` when absence is an error.

---

## 🛠️ Build & Run

From `DailyTask/Day15`:

```powershell
mvn clean compile exec:java
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:

```powershell
git add DailyTask/Day15
git commit -m "Day 15 - Subscription Calculator with java.time and Optional"
git push origin main
```
