# Day 26: Externalized Config, Profiles (`dev` / `prod`), Actuator & Auto-Config Report

## 📌 Summary
A simple Spring Boot app demonstrating:
- **Web + Actuator starters** (`spring-boot-starter-web`, `spring-boot-starter-actuator`)
- **3 externalized settings** bound with `@ConfigurationProperties(prefix = "app.settings")`
- **Profile switching** between `dev` (`application-dev.properties`) and `prod` (`application-prod.properties`)
- **Auto-configuration report** using `--debug` (`CONDITIONS EVALUATION REPORT`) and `/actuator/conditions`

---

## 📁 Files

```text
DailyTask/Day26/
├── pom.xml
├── README.md
└── src/main/
    ├── resources/
    │   ├── application.properties          # Default profile (dev) & Actuator exposure
    │   ├── application-dev.properties      # Dev values for app.settings.*
    │   └── application-prod.properties     # Prod values for app.settings.*
    └── java/com/hcl/configdemo/
        ├── AppSettingsProperties.java      # @ConfigurationProperties(prefix = "app.settings")
        ├── SettingsController.java         # GET /api/settings
        └── ConfigProfilesApplication.java  # Main app + startup log
```

---

## 🧠 Quick Revise Notes

### 1. `@ConfigurationProperties` (vs `@Value`)
- Groups related properties into a type-safe Java bean (`AppSettingsProperties`).
- Prefix `app.settings` maps `app.settings.environment-name`, `app.settings.max-retries`, and `app.settings.support-email` (relaxed binding: kebab-case -> camelCase).
- Enabled via `@EnableConfigurationProperties(AppSettingsProperties.class)` on the main class.

### 2. Spring Profiles (`dev` vs `prod`)
| Setting (`app.settings.*`) | `dev` (`application-dev.properties`) | `prod` (`application-prod.properties`) |
|---|---|---|
| `environment-name` | `Development` | `Production` |
| `max-retries` | `5` | `2` |
| `support-email` | `dev-support@example.com` | `prod-support@example.com` |

- `application.properties` sets `spring.profiles.active=dev` as the default.
- Override at runtime with `--spring.profiles.active=prod`.

### 3. Auto-Configuration Report (`--debug` & Actuator)
- Passing `--debug` at startup prints the **`CONDITIONS EVALUATION REPORT`** showing:
  - **Positive matches**: Auto-configurations applied (e.g., `WebMvcAutoConfiguration`, `JacksonAutoConfiguration`).
  - **Negative matches**: Auto-configurations skipped and why (missing class/bean/property).
- Actuator also exposes this over HTTP at `/actuator/conditions` (along with `/actuator/health` and `/actuator/env`).

---

## 🛠️ How to Run

### 1. Run with default `dev` profile + `--debug` (auto-configuration report)
```powershell
cd "d:\HCLTech\DailyTask\Day26"
mvn spring-boot:run "-Dspring-boot.run.arguments=--debug"
```
Check endpoints:
- App settings: `http://localhost:8080/api/settings`
- Health check: `http://localhost:8080/actuator/health`
- Auto-config conditions: `http://localhost:8080/actuator/conditions`

### 2. Switch to `prod` profile
```powershell
cd "d:\HCLTech\DailyTask\Day26"
mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=prod"
```
Then visit `http://localhost:8080/api/settings` to see `Production`, `maxRetries: 2`, and `prod-support@example.com`.

*(Note: `target/` is already ignored in root `.gitignore`, so compiled jars/classes won't be pushed.)*

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day26
git commit -m "Add Day 26 - Spring Boot Web, Actuator, @ConfigurationProperties, Profiles & Debug Report"
git push origin main
```
