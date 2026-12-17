# Day 28: Books REST API (In-Memory CRUD, Query Search, `201 + Location`, `204`)

## 📌 Summary
A simple Spring Boot REST API for managing books in memory (`ConcurrentHashMap` + `AtomicLong`):
- **Full CRUD** (`GET`, `POST`, `PUT`, `DELETE`) on `/api/books`
- **Query param search** (`?title=...&author=...&available=true`)
- **`201 Created` + `Location` header** when creating a book
- **`204 No Content`** when deleting a book (`404 Not Found` if ID does not exist)
- **Postman collection** (`books-api.postman_collection.json`) ready to import & test

---

## 📁 Files

```text
DailyTask/Day28/
├── pom.xml
├── books-api.postman_collection.json   # Import directly into Postman
├── README.md
└── src/main/
    ├── resources/
    │   └── application.properties
    └── java/com/hcl/books/
        ├── Book.java                   # Book model + validation (@NotBlank, @Min)
        ├── BookService.java            # ConcurrentHashMap in-memory store & search
        ├── BookController.java         # REST endpoints + 201 Location / 204 Delete
        └── BooksApiApplication.java    # Spring Boot entry point
```

---

## 🧠 Quick Revise Notes

| Endpoint | Method | Purpose | Status Codes |
|---|---|---|---|
| `/api/books` | `GET` | List all or search via `?title=&author=&available=` | `200 OK` |
| `/api/books/{id}` | `GET` | Fetch single book | `200 OK`, `404 Not Found` |
| `/api/books` | `POST` | Create book (`ResponseEntity.created(location).body(book)`) | `201 Created` (+ `Location`), `400 Bad Request` |
| `/api/books/{id}` | `PUT` | Update existing book | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `/api/books/{id}` | `DELETE` | Delete book (`ResponseEntity.noContent().build()`) | `204 No Content`, `404 Not Found` |

### Key Implementation Highlights
1. **`201 Created` + `Location` Header**:
   ```java
   URI location = ServletUriComponentsBuilder
           .fromCurrentRequest()
           .path("/{id}")
           .buildAndExpand(created.getId())
           .toUri();
   return ResponseEntity.created(location).body(created);
   ```
2. **`204 No Content` on Delete**:
   - Returns `ResponseEntity.noContent().build()` when deleted, or `404 Not Found` if the ID isn't in the map.
3. **In-Memory Thread-Safe Storage**:
   - Uses `ConcurrentHashMap<Long, Book>` and `AtomicLong` for safe ID generation without a database.

---

## 🛠️ How to Run & Test with Postman

### 1. Start the API
```powershell
cd "d:\HCLTech\DailyTask\Day28"
mvn spring-boot:run
```
Server runs at `http://localhost:8080`.

### 2. Test in Postman
1. Open **Postman** → **Import** → select `d:\HCLTech\DailyTask\Day28\books-api.postman_collection.json`.
2. Run the requests in order (`1` to `6`):
   - **1. Get All Books** → returns the 3 seeded books (`200 OK`).
   - **2. Search Books** → `?title=spring&available=true` filters matching books (`200 OK`).
   - **4. Create Book** → returns **`201 Created`** and header **`Location: http://localhost:8080/api/books/4`**.
   - **5. Update Book** → updates book `4` (`200 OK`).
   - **6. Delete Book** → returns **`204 No Content`** with an empty body.

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day28
git commit -m "Add Day 28 - In-Memory Books REST API + Postman Collection"
git push origin main
```
