# Day 29: Extended Books API (JSON/XML Negotiation, `PATCH`, Nested `/authors/{id}/books`)

## 📌 Summary
Extends the Day 28 in-memory Books REST API with three key REST capabilities:
1. **Content Negotiation (`Accept` header)** — Returns **JSON** (`Accept: application/json`) or **XML** (`Accept: application/xml`) using `jackson-dataformat-xml`.
2. **`PATCH /api/books/{id}`** — Partial update (only modifies non-null fields sent in the request body).
3. **Nested Author Resource (`/api/authors/{id}/books`)** — Lists or creates books scoped under a specific author (`404 Not Found` if author ID does not exist).

---

## 📁 Files

```text
DailyTask/Day29/
├── pom.xml                                      # Added jackson-dataformat-xml
├── books-api-extended.postman_collection.json   # Postman collection for Day 29 features
├── README.md
└── src/main/
    ├── resources/
    │   └── application.properties
    └── java/com/hcl/books/
        ├── Author.java                          # Author model (@JacksonXmlRootElement)
        ├── Book.java                            # Book model linked to authorId
        ├── BookPatchRequest.java                # Nullable fields for PATCH partial updates
        ├── BookService.java                     # In-memory store for authors & books
        ├── BookController.java                  # /api/books CRUD + PATCH + JSON/XML
        ├── AuthorController.java                # /api/authors & /api/authors/{id}/books
        └── BooksApiApplication.java             # Spring Boot entry point
```

---

## 🧠 Quick Revise Notes

### 1. JSON & XML via `Accept` Header (Content Negotiation)
- Adding `jackson-dataformat-xml` registers Jackson's `MappingJackson2XmlHttpMessageConverter`.
- `produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE }` lets Spring pick the output format automatically:
  - `Accept: application/json` → returns JSON (`Content-Type: application/json`)
  - `Accept: application/xml` → returns XML (`Content-Type: application/xml`)

### 2. `PUT` vs `PATCH`
| Aspect | `PUT /api/books/{id}` | `PATCH /api/books/{id}` |
|---|---|---|
| Semantics | Replaces the **entire** resource | Updates **only supplied** fields |
| Payload | All required fields must be sent | Only changed fields (e.g., `{"available": false}`) |
| Null handling | Overwrites/fails validation | `null` fields in `BookPatchRequest` are ignored |

### 3. Nested Resource (`/api/authors/{id}/books`)
- `GET /api/authors/{id}/books` → returns all books belonging to author `{id}` (`404` if author doesn't exist).
- `POST /api/authors/{id}/books` → creates a book under author `{id}`, returning `201 Created` + `Location: /api/books/{newId}`.

---

## 🛠️ How to Run & Test

### 1. Start the API
```powershell
cd "d:\HCLTech\DailyTask\Day29"
mvn spring-boot:run
```
Server runs at `http://localhost:8080`.

### 2. Quick `curl.exe` Checks (PowerShell)
```powershell
# JSON vs XML via Accept header
curl.exe -s -H "Accept: application/json" http://localhost:8080/api/books/1
curl.exe -s -H "Accept: application/xml" http://localhost:8080/api/books/1

# Partial update with PATCH
curl.exe -s -X PATCH http://localhost:8080/api/books/1 -H "Content-Type: application/json" -d "{\"available\":false}"

# Nested resource: books of author 2
curl.exe -s -H "Accept: application/json" http://localhost:8080/api/authors/2/books
```
Or import `books-api-extended.postman_collection.json` in Postman.

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day29
git commit -m "Add Day 29 - Books API (JSON/XML Accept, PATCH, Nested /authors/{id}/books)"
git push origin main
```
