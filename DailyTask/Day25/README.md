# Day 25: Notification Lab (Spring Core — DI, Qualifiers, Lifecycle & Scopes)

## 📌 Summary
A simple Spring Boot console lab demonstrating:
- Interface `NotificationSender` with `EmailNotificationSender` (`@Primary`) and `SmsNotificationSender`
- **Constructor Injection** choosing implementations with `@Primary` and `@Qualifier`
- **Bean Lifecycle** callbacks (`Constructor` → `@PostConstruct` → `@PreDestroy`)
- **Bean Scopes** (`singleton` vs `prototype`) compared using `System.identityHashCode(...)`

---

## 📁 Files

```text
DailyTask/Day25/
├── pom.xml
├── README.md
└── src/main/
    ├── resources/
    │   └── application.properties
    └── java/com/hcl/notification/
        ├── NotificationSender.java          # Interface
        ├── EmailNotificationSender.java       # @Component("emailSender") + @Primary
        ├── SmsNotificationSender.java         # @Component("smsSender")
        ├── NotificationService.java           # Constructor injection (@Primary & @Qualifier)
        ├── SingletonTracker.java              # Default singleton scope
        ├── PrototypeTracker.java              # @Scope("prototype")
        └── NotificationLabApplication.java    # Main runner + scope & lifecycle demo
```

---

## 🧠 Quick Revise Notes

### 1. `@Primary` vs `@Qualifier` (with Constructor Injection)
- When multiple beans implement `NotificationSender`, Spring throws `NoUniqueBeanDefinitionException` unless we resolve ambiguity:
  - **`@Primary`**: Marks `EmailNotificationSender` as the default bean when no `@Qualifier` is provided.
  - **`@Qualifier("smsSender")`**: Explicitly selects `SmsNotificationSender` in the `NotificationService` constructor.
  - If both are present, **`@Qualifier` overrides `@Primary`**.

### 2. Bean Lifecycle
1. **Instantiation**: Bean constructor runs and dependencies are injected.
2. **`@PostConstruct`**: Runs right after dependency injection completes (init logic).
3. **Bean Ready**: Application uses the bean.
4. **`@PreDestroy`**: Runs when `context.close()` shuts down the Spring container.

### 3. Singleton vs Prototype (`System.identityHashCode`)
| Feature | Singleton (Default) | Prototype (`@Scope("prototype")`) |
|---|---|---|
| Creation time | Eagerly at container startup | Lazily on each `getBean()` call |
| Instances per container | **1 shared instance** | **New instance every time** |
| `System.identityHashCode` | Same across calls | Different across calls |
| `@PostConstruct` | Called once | Called for each created instance |
| `@PreDestroy` | Called on `context.close()` | **Not called** by Spring |

---

## 🛠️ How to Run

```powershell
cd "d:\HCLTech\DailyTask\Day25"
mvn -q spring-boot:run
```

*(Note: `target/` is already ignored in root `.gitignore`, so only source files and `README.md` will be committed.)*

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day25
git commit -m "Add Day 25 - Notification Lab (DI, Primary/Qualifier, Lifecycle, Scopes)"
git push origin main
```
