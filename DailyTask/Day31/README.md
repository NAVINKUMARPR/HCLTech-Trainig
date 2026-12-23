# Day 31: Swagger UI, OpenAPI Docs, Exported `openapi.json` & Validation

## 📌 Summary
Adds interactive **Swagger UI** and **OpenAPI 3.1** documentation to the Books API with:
- API metadata (`@OpenAPIDefinition`, `@Info`, `@License`, `@Server`)
- Operation summaries, descriptions, and query/path parameter examples (`@Tag`, `@Operation`, `@Parameter`)
- DTO field descriptions and examples (`@Schema`)
- Documented `400` and `404` `ProblemDetail` (`application/problem+json`) error responses (`@ApiResponse`, `@ExampleObject`)
- Exported `openapi.json` validated via Redocly CLI (`npx -y @redocly/cli lint openapi.json`)

---

## 📁 Files

```text
DailyTask/Day31/
├── pom.xml                          # Added springdoc-openapi-starter-webmvc-ui:2.8.6
├── openapi.json                     # Exported OpenAPI 3.1 specification (validated)
├── README.md
└── src/main/
    ├── resources/
    │   └── application.properties   # Swagger UI & api-docs paths
    └── java/com/hcl/books/
        ├── BooksApiApplication.java
        ├── config/OpenApiConfig.java
        ├── validation/
        │   ├── ValidIsbn.java
        │   └── IsbnValidator.java
        ├── dto/
        │   ├── CreateBookRequest.java
        │   ├── PatchBookRequest.java
        │   ├── BookResponse.java
        │   └── ApiProblemResponse.java
        ├── exception/
        │   ├── BookNotFoundException.java
        │   └── GlobalExceptionHandler.java
        ├── service/BookService.java
        └── controller/BookController.java
```

---

## 🧠 Quick Revise Notes

### 1. Springdoc OpenAPI URLs
With `springdoc-openapi-starter-webmvc-ui` added:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
- **OpenAPI YAML**: `http://localhost:8080/v3/api-docs.yaml`

### 2. Core OpenAPI Annotations Cheat Sheet
| Annotation | Placement | Purpose |
|---|---|---|
| `@OpenAPIDefinition` | Config class | Title, version, description, contact, license, servers |
| `@Tag` | Controller | Groups endpoints under a named section in Swagger UI |
| `@Operation` | Endpoint method | Summary & detailed description of the endpoint |
| `@ApiResponse` | Endpoint method | Documents status codes (`200`, `201`, `204`, `400`, `404`), headers, and error examples |
| `@Parameter` | `@PathVariable` / `@RequestParam` | Parameter description and example |
| `@Schema` | DTO class / fields | Field descriptions, min/max, and examples |

---

## 🛠️ How to Run, Export & Validate `openapi.json`

### 1. Start the App & Open Swagger UI
```powershell
cd "d:\HCLTech\DailyTask\Day31"
mvn spring-boot:run
```
Open in browser: `http://localhost:8080/swagger-ui.html`

### 2. Export `openapi.json`
With the app running:
```powershell
curl.exe -s http://localhost:8080/v3/api-docs -o openapi.json
```

### 3. Validate `openapi.json` via CLI (or paste into https://editor.swagger.io)
```powershell
npx -y @redocly/cli lint openapi.json
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day31
git commit -m "Add Day 31 - Books API Swagger UI, OpenAPI Examples & Validated openapi.json"
git push origin main
```
