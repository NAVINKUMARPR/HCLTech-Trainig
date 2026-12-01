# Day 13: Product Filter Engine (Functional Interfaces & Method References)

## 📌 Summary
A simple Java Product Filter Engine demonstrating Java's 4 core functional interfaces and rewriting every eligible lambda into a method reference:
- **`Predicate<Product>`**: Composed filters for `inStock`, `price`, and `category` using `.and()`, `.or()`, and `.negate()`.
- **`Function<T, R>`**: Chained transformations using `.andThen()`.
- **`Consumer<T>`**: Printing filtered/transformed output with `System.out::println`.
- **`Supplier<T>`**: Providing default `Product` instances via constructor and static method references.
- **Method References**: Every lambda that simply delegates to an existing method or constructor is written as a method reference.

---

## 📁 Project Structure

```text
DailyTask/Day13/
├── pom.xml
├── README.md
└── src/main/java/com/hcl/filter/
    ├── Product.java              # Product model + helper methods
    ├── ProductFilterEngine.java  # filter, transform, processAll, findFirstOrDefault
    └── ProductFilterApp.java     # Main runner demonstrating all 4 interfaces
```

---

## 🧠 Quick Revision Cheat Sheet

| Functional Interface | Abstract Method | Common Composition | Example in Day 13 |
|---|---|---|---|
| **`Predicate<T>`** | `boolean test(T t)` | `.and()`, `.or()`, `.negate()` | `Product::isInStock` composed with price & category |
| **`Function<T, R>`** | `R apply(T t)` | `.andThen()`, `.compose()` | `applyDiscount.andThen(toSummary).andThen(toUpper)` |
| **`Consumer<T>`** | `void accept(T t)` | `.andThen()` | `System.out::println` |
| **`Supplier<T>`** | `T get()` | — | `Product::new`, `ProductFilterApp::defaultCatalog` |

---

## 🔁 Lambda → Method Reference Guide (All 4 Types)

| Type | Syntax | Lambda Form | Method Reference Used |
|---|---|---|---|
| **Instance method (arbitrary object)** | `ClassName::method` | `p -> p.isInStock()` | `Product::isInStock` |
| **Instance method (arbitrary object)** | `ClassName::method` | `s -> s.toUpperCase()` | `String::toUpperCase` |
| **Instance method (specific object)** | `object::method` | `s -> System.out.println(s)` | `System.out::println` |
| **Static method** | `ClassName::staticMethod` | `s -> ProductFilterApp.addDealTag(s)` | `ProductFilterApp::addDealTag` |
| **Constructor** | `ClassName::new` | `() -> new Product()` | `Product::new` |

> **When can a lambda NOT be a method reference?**  
> When it adds extra logic or arguments, such as `p -> p.getPrice() <= 100.0` or `p -> "Electronics".equalsIgnoreCase(p.getCategory())`.

---

## 🛠️ Build & Run

From `DailyTask/Day13`:

```powershell
mvn clean compile exec:java
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:

```powershell
git add DailyTask/Day13
git commit -m "Day 13 - Product Filter Engine with Predicate, Function, Consumer, Supplier, and Method References"
git push origin main
```
