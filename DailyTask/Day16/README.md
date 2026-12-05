# Day 16: Price Aggregator (`ExecutorService`, `Callable`, & `CompletableFuture`)

## 📌 Summary
A simple Java Price Aggregator comparing three execution strategies for fetching prices from 3 simulated slow suppliers (1.2 s, 1.8 s, and 1.4 s):
1. **Sequential**: Calls each supplier one after another (`~1.2s + 1.8s + 1.4s = ~4.4s`).
2. **`ExecutorService` + `Callable`**: Submits all 3 `Callable<SupplierQuote>` tasks in parallel to a fixed thread pool (`~1.8s`, bounded by the slowest supplier).
3. **`CompletableFuture.allOf`**: Launches 3 async `supplyAsync` tasks and waits for all with `CompletableFuture.allOf(...).join()` (`~1.8s`).
4. **Error Handling with `.exceptionally(...)`**: Recovers when Supplier C throws an exception by returning an unavailable fallback quote so the remaining suppliers still yield the best price.

---

## 📁 Project Structure

```text
DailyTask/Day16/
├── pom.xml
├── README.md
└── src/main/java/com/hcl/priceaggregator/
    ├── SupplierQuote.java         # Record holding supplierName, price, and available flag
    ├── SupplierClient.java        # Simulated slow supplier calls (Thread.sleep 1.2s-1.8s)
    └── PriceAggregatorApp.java    # Runs Sequential, ExecutorService, CompletableFuture & timing comparison
```

---

## 🧠 Quick Revision Cheat Sheet

| Approach | Key APIs | Total Time | Notes |
|---|---|---|---|
| **Sequential** | Direct method calls | Sum of all delays (`~4470 ms`) | Blocks on each call before starting the next |
| **`ExecutorService` + `Callable`** | `Executors.newFixedThreadPool(3)`, `invokeAll(tasks)`, `Future.get()` | Max delay (`~1863 ms`) | `Callable` returns a value & throws checked exceptions |
| **`CompletableFuture.allOf`** | `CompletableFuture.supplyAsync(...)`, `allOf(...).join()` | Max delay (`~1884 ms`) | Non-blocking composition; `.join()` unwraps results |
| **Failure Fallback** | `.exceptionally(ex -> fallback)` | Max delay (`~1836 ms`) | Catches async exception and returns fallback `SupplierQuote` |

### Key Snippets to Remember
- **ExecutorService (Java 21 try-with-resources):**
  ```java
  try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
      List<Future<SupplierQuote>> futures = executor.invokeAll(tasks);
      // futures.get(0).get() ...
  }
  ```
- **CompletableFuture + `allOf` + `exceptionally`:**
  ```java
  CompletableFuture<SupplierQuote> f3 = CompletableFuture
          .supplyAsync(() -> CLIENT.fetchPrice("Supplier C", 1400, 520.00, true), pool)
          .exceptionally(ex -> SupplierQuote.unavailable("Supplier C"));

  CompletableFuture.allOf(f1, f2, f3).join();
  ```
- Notice `ex.getCause()` inside `.exceptionally(ex -> ...)` gives the original exception thrown inside `supplyAsync` (wrapped in `CompletionException`).

---

## 📊 Sample Output & Timing Comparison

```text
=== Timing Comparison ===
Sequential                 : 4470 ms
ExecutorService + Callable : 1863 ms
CompletableFuture.allOf    : 1884 ms
CompletableFuture + fallback: 1836 ms
```

---

## 🛠️ Build & Run

From `DailyTask/Day16`:

```powershell
mvn clean compile exec:java
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:

```powershell
git add DailyTask/Day16
git commit -m "Day 16 - Price Aggregator with ExecutorService and CompletableFuture"
git push origin main
```
