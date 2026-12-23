# Day 30: Books API Validation, `@ValidIsbn`, and Global `ProblemDetail` Handler

## 📌 Summary
Adds Bean Validation to the Books API DTOs along with:
1. **Validated Request/Response DTOs** (`CreateBookRequest`, `PatchBookRequest`, `BookResponse`)
2. **Custom `@ValidIsbn` annotation + `IsbnValidator`** (checks ISBN-10 mod-11 and ISBN-13 mod-10 checksums)
3. **Global `@RestControllerAdvice` (`GlobalExceptionHandler`)** returning RFC 9457 **`ProblemDetail`** (`400 Bad Request` with an `errors` list of field errors, and `404 Not Found` when a book ID does not exist)

---

## 📁 Files

```text
DailyTask/Day30/
├── pom.xml
├── books-api-validation.postman_collection.json
├── README.md
└── src/main/
    ├── resources/
    │   └── application.properties
    └── java/com/hcl/books/
        ├── BooksApiApplication.java
        ├── validation/
        │   ├── ValidIsbn.java                # Custom @Constraint annotation
        │   └── IsbnValidator.java            # ISBN-10 & ISBN-13 checksum validator
        ├── dto/
        │   ├── CreateBookRequest.java        # @NotBlank, @Size, @ValidIsbn, @Min/@Max
        │   ├── PatchBookRequest.java         # Optional fields validated when non-null
        │   └── BookResponse.java             # Response record
        ├── exception/
        │   ├── BookNotFoundException.java
        │   └── GlobalExceptionHandler.java   # @RestControllerAdvice -> ProblemDetail
        ├── service/
        │   └── BookService.java
        └── controller/
            └── BookController.java
```

---

## 🧠 Quick Revise Notes

### 1. Custom Validation Annotation (`@ValidIsbn`)
- Every Jakarta Bean Validation annotation needs:
  - `@Constraint(validatedBy = IsbnValidator.class)`
  - `@Target({ ElementType.FIELD, ElementType.PARAMETER })`
  - `@Retention(RetentionPolicy.RUNTIME)`
  - `message()`, `groups()`, and `payload()` methods
- `IsbnValidator` implements `ConstraintValidator<ValidIsbn, String>`:
  - Returns `true` when `value == null` so `@NotBlank` handles requiredness on `CreateBookRequest`, while `PatchBookRequest` can omit `isbn`.
  - Strips hyphens/spaces and validates **ISBN-10** (weighted mod 11, supports trailing `X`) or **ISBN-13** (alternating `1`/`3` weights mod 10).

### 2. Global `ProblemDetail` Handler (`@RestControllerAdvice`)
- Catches `MethodArgumentNotValidException` triggered by `@Valid`:
  - Returns Spring 6's `ProblemDetail` (`Content-Type: application/problem+json`, status `400`).
  - Attaches `errors`: list of `{ "field", "rejectedValue", "message" }`.
- Catches `BookNotFoundException`:
  - Returns `ProblemDetail` with status `404`.

### Sample `400` `ProblemDetail` Response
```json
{
  "type": "urn:problem-type:validation-error",
  "title": "Validation Error",
  "status": 400,
  "detail": "Request validation failed",
  "timestamp": "2026-12-23T03:20:00Z",
  "errors": [
    { "field": "isbn", "rejectedValue": "123-INVALID", "message": "must be a valid ISBN-10 or ISBN-13" },
    { "field": "publishedYear", "rejectedValue": 1800, "message": "publishedYear must be >= 1900" }
  ]
}
```

---

## 🛠️ How to Run & Test

```powershell
cd "d:\HCLTech\DailyTask\Day30"
mvn spring-boot:run
```
Server runs at `http://localhost:8080`.

Quick validation test:
```powershell
curl.exe -s -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d "{\"title\":\"A\",\"author\":\"\",\"isbn\":\"123-BAD\",\"publishedYear\":1800}"
```
Or import `books-api-validation.postman_collection.json` into Postman.

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day30
git commit -m "Add Day 30 - Books API DTO Validation, @ValidIsbn & ProblemDetail Handler"
git push origin main
```
