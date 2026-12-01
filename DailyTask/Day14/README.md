# Day 14: Sales Analytics (Streams, Collectors & Parallel Timing)

## 📌 Summary
A simple Java Sales Analytics program over **1,000 generated orders** demonstrating core Stream collectors and parallel stream performance:
- **Revenue by Category**: `Collectors.groupingBy` + `Collectors.summingDouble`
- **Top 3 Customers**: Group by customer revenue, sort descending, `.limit(3)`
- **Orders Partitioned by Status**: `Collectors.partitioningBy(Order::isCompleted)`
- **Average Basket Size**: `Collectors.averagingInt(Order::quantity)` & `Collectors.averagingDouble(Order::totalAmount)`
- **Comma-Joined Product List**: `.map(Order::product).distinct().sorted().collect(Collectors.joining(", "))`
- **Sequential vs Parallel Timing**: Benchmarks `stream()` vs `parallelStream()` on a CPU-heavy `mapToDouble` operation

---

## 📁 Project Structure

```text
DailyTask/Day14/
├── pom.xml
├── README.md
└── src/main/java/com/hcl/analytics/
    ├── Order.java               # Order record + Status enum + helpers
    └── SalesAnalyticsApp.java   # Generates 1,000 orders & runs all analytics
```

---

## 🧠 Quick Revision Cheat Sheet

| Task | Stream / Collector Pattern | Notes |
|---|---|---|
| **Revenue by category** | `groupingBy(Order::category, summingDouble(Order::totalAmount))` | Downstream collector sums directly into `Map<String, Double>` |
| **Top N entries** | `.entrySet().stream().sorted(comparingByValue(reverseOrder())).limit(3)` | Sort map entries by value descending |
| **Partition by boolean** | `partitioningBy(Order::isCompleted)` | Always returns a `Map<Boolean, List<T>>` with both `true` and `false` keys |
| **Average basket size** | `averagingInt(Order::quantity)` / `averagingDouble(Order::totalAmount)` | Computes mean items per order and mean order revenue |
| **Comma-joined list** | `.map(Order::product).distinct().sorted().collect(joining(", "))` | Deduplicates and sorts before joining |
| **Parallel vs Sequential** | `orders.stream()` vs `orders.parallelStream()` | Parallel shines on **CPU-bound**, stateless tasks; avoid for tiny/fast maps or I/O |

---

## 🛠️ Build & Run

From `DailyTask/Day14`:

```powershell
mvn clean compile exec:java
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:

```powershell
git add DailyTask/Day14
git commit -m "Day 14 - Sales Analytics with Streams, Collectors, and Parallel Timing"
git push origin main
```
