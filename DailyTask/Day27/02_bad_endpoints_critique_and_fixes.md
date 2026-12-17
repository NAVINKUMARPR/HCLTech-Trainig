# Critique & Fix of 10 Badly Designed REST Endpoints

Each example below shows a common REST anti-pattern, explains why it is problematic, and provides the clean RESTful fix.

---

### 1. `GET /deleteBook?id=5`
- **Critique**:
  1. Uses `GET` (which must be **safe and read-only**) to mutate/delete server state — crawlers, link prefetchers, or accidental browser refreshes can delete data.
  2. Puts a verb (`deleteBook`) in the URL instead of relying on the HTTP method.
  3. Uses a query param `?id=5` to identify a specific resource instead of a path segment.
- **Fix**: `DELETE /api/v1/books/5` → `204 No Content` (or `404 Not Found` if missing)

---

### 2. `POST /getAllBooks`
- **Critique**:
  1. Uses `POST` for a read-only fetch; breaks HTTP caching, bookmarking, and idempotency expectations.
  2. Verb (`getAll`) in URL and camelCase naming.
- **Fix**: `GET /api/v1/books` → `200 OK`

---

### 3. `POST /createNewStudent` (returning `200 OK` with empty body)
- **Critique**:
  1. Redundant verb `createNew` in URL (`POST` already means create).
  2. Singular noun `Student` + camelCase instead of lowercase plural `students`.
  3. Returns `200 OK` instead of `201 Created` with the created representation and `Location` header.
- **Fix**: `POST /api/v1/students` → `201 Created` (+ `Location: /api/v1/students/{id}`)

---

### 4. `GET /book/create?title=CleanCode&author=Bob`
- **Critique**:
  1. Mutates state using `GET`.
  2. Passes creation payload in URL query parameters instead of the JSON request body (URL length limits, logged in server/proxy history).
  3. Singular `book` and verb `create` in path.
- **Fix**: `POST /api/v1/books` with JSON body `{"title": "Clean Code", "author": "Bob"}` → `201 Created`

---

### 5. `POST /updateBookStatus/5?status=DAMAGED`
- **Critique**:
  1. Uses `POST` (non-idempotent create) instead of `PATCH` for a partial resource update.
  2. Verb `updateBookStatus` in URL; state changes should be sent in the request body, not query params.
- **Fix**: `PATCH /api/v1/books/5` with JSON body `{"status": "DAMAGED"}` → `200 OK`

---

### 6. `GET /students_list` and `GET /Books/Details/12`
- **Critique**:
  1. Inconsistent casing (`snake_case` vs `PascalCase`) across endpoints.
  2. Unnecessary noise words (`_list`, `Details`).
- **Fix**:
  - `GET /api/v1/students` → `200 OK`
  - `GET /api/v1/books/12` → `200 OK` (use lowercase kebab-case if multi-word, e.g., `/overdue-loans`)

---

### 7. `GET /api/v1/borrowBook/student/12/book/5`
- **Critique**:
  1. Uses `GET` for a state-changing borrow operation.
  2. Uses RPC-style action path (`borrowBook`) instead of modeling a `loans` resource.
- **Fix**: `POST /api/v1/loans` with body `{"studentId": 12, "bookId": 5}` → `201 Created` (or `409 Conflict` if out of stock)

---

### 8. `GET /books/999` returning `200 OK` with `{"error": "Book not found"}`
- **Critique**:
  1. Lies at the HTTP transport layer: clients and monitoring tools see `200 OK` even though the request failed.
  2. Forces every client to inspect custom JSON error flags instead of standard HTTP status codes.
- **Fix**: `GET /api/v1/books/999` → `404 Not Found` with a standard JSON error body (`status: 404`, `message: "Book 999 not found"`)

---

### 9. `PUT /api/v1/books/5/title` with plain text `"New Title"`
- **Critique**:
  1. Exposes a single scalar field as its own URL endpoint, leading to endpoint explosion (`/title`, `/author`, `/copies`, ...).
  2. `PUT` is meant to replace the full resource representation, not a single field.
- **Fix**: `PATCH /api/v1/books/5` with JSON body `{"title": "New Title"}` → `200 OK`

---

### 10. `GET /api/v1/students?email=alice@school.edu&password=secret` (or `/students/5/loans/10/books/3/authors/1`)
- **Critique**:
  1. **Sensitive data in URL**: Query strings are stored in browser history, server access logs, and proxy logs. Authentication/credentials must never be in a `GET` URL.
  2. **Overly deep nesting** (`/a/{id}/b/{id}/c/{id}/d/{id}`) couples routes tightly and becomes unreadable; limit nesting to 1 level (`/students/{id}/loans`).
- **Fix**:
  - For login/auth: `POST /api/v1/auth/login` with credentials in the HTTPS request body → `200 OK` (or `401 Unauthorized`).
  - For direct resource lookup: `GET /api/v1/authors/1` or `GET /api/v1/students/5/loans` → `200 OK`.

---

## Summary Table

| # | Bad Endpoint | Main Violation | Fixed Endpoint & Status |
|---|---|---|---|
| 1 | `GET /deleteBook?id=5` | `GET` mutates state, verb in URL, ID in query | `DELETE /api/v1/books/5` (`204`) |
| 2 | `POST /getAllBooks` | `POST` for read, verb in URL | `GET /api/v1/books` (`200`) |
| 3 | `POST /createNewStudent` (`200`) | Verb + singular noun, wrong status | `POST /api/v1/students` (`201`) |
| 4 | `GET /book/create?title=...` | `GET` mutates state, payload in query | `POST /api/v1/books` (`201`) |
| 5 | `POST /updateBookStatus/5?status=...` | `POST` for partial update, verb in URL | `PATCH /api/v1/books/5` (`200`) |
| 6 | `GET /students_list` / `/Books/Details/12` | Inconsistent casing, noise words | `GET /api/v1/students`, `/books/12` (`200`) |
| 7 | `GET /borrowBook/student/12/book/5` | `GET` mutates state, RPC verb path | `POST /api/v1/loans` (`201`) |
| 8 | `GET /books/999` → `200 OK` error JSON | Misleading `200` on failure | `GET /api/v1/books/999` (`404`) |
| 9 | `PUT /api/v1/books/5/title` | Field-level endpoint, `PUT` misuse | `PATCH /api/v1/books/5` (`200`) |
| 10 | `GET /students?password=...` / deep nesting | Credentials in URL / >1 level nesting | `POST /api/v1/auth/login` (`200`), `GET /api/v1/students/5/loans` (`200`) |
