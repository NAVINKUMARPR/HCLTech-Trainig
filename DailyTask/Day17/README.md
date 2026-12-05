# Day 17: Shape & Invoice Lab (Modern Java 11–21 Features)

## 📌 Summary
A simple Java lab covering modern Java language and standard library features:
1. **`sealed interface Shape permits Circle, Rectangle, Triangle`**: Restricts inheritance strictly to 3 `record` types.
2. **Exhaustive Pattern-Matching `switch`**: Computes area directly via Java 21 record deconstruction (`case Circle(double r) -> ...`) with no `default` branch required.
3. **Text Block (`""" ... """`)**: Formats a clean multi-line invoice email template using `.formatted(...)`.
4. **`List.of()` Immutability**: Demonstrates `UnsupportedOperationException` when attempting `.add(...)` on an unmodifiable list.
5. **String Cleaning (`strip()` & `isBlank()`)**: Removes Unicode whitespace and handles blank user input cleanly.

---

## 📁 Project Structure

```text
DailyTask/Day17/
├── pom.xml
├── README.md
└── src/main/java/com/hcl/shapeinvoice/
    ├── Shape.java                 # sealed interface permitting Circle, Rectangle, Triangle
    ├── Circle.java                # record Circle(double radius)
    ├── Rectangle.java             # record Rectangle(double width, double height)
    ├── Triangle.java              # record Triangle(double base, double height)
    └── ShapeInvoiceLabApp.java    # Console demo for all 5 features
```

---

## 🧠 Quick Revision Cheat Sheet

| Feature | Java Version | Key Syntax / Behavior |
|---|---|---|
| **`sealed` + `permits`** | Java 17 | `public sealed interface Shape permits Circle, Rectangle, Triangle` |
| **Exhaustive `switch` + Record Patterns** | Java 21 | `case Circle(double r) -> Math.PI * r * r;` (compiler enforces all permitted types) |
| **Text Blocks** | Java 15 | `""" ... """.formatted(...)` preserves relative indentation cleanly |
| **`List.of(...)`** | Java 9 | Returns an unmodifiable list; `add`/`set`/`remove` throws `UnsupportedOperationException` |
| **`strip()` & `isBlank()`** | Java 11 | `strip()` handles Unicode whitespace (unlike ASCII-only `trim()`); `isBlank()` checks empty or whitespace-only |

---

## 🛠️ Build & Run

From `DailyTask/Day17`:

```powershell
mvn clean compile exec:java
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:

```powershell
git add DailyTask/Day17
git commit -m "Day 17 - Shape & Invoice Lab with Sealed Types, Pattern Switch, and Text Blocks"
git push origin main
```
