# School Library REST API Design (On Paper)

Base URL: `/api/v1`  
Content-Type: `application/json`

---

## 1. Core Resources
1. **`books`** — Book catalog in the school library
2. **`students`** — Registered student borrowers
3. **`loans`** — Book borrow / renew / return records linking a student and a book

---

## 2. Endpoints Design Table

### 📚 Books (`/books`)
| Action | Method | URL | Success Status | Common Error Statuses | Notes |
|---|---|---|---|---|---|
| List / search books | `GET` | `/api/v1/books?author=Martin&available=true&page=0&size=10` | `200 OK` | `400 Bad Request` | Supports filtering & pagination |
| Get a single book | `GET` | `/api/v1/books/{bookId}` | `200 OK` | `404 Not Found` | Path param identifies resource |
| Add a new book | `POST` | `/api/v1/books` | `201 Created` | `400 Bad Request`, `409 Conflict` | Returns `Location: /api/v1/books/{id}`; `409` if duplicate ISBN |
| Replace entire book | `PUT` | `/api/v1/books/{bookId}` | `200 OK` | `400 Bad Request`, `404 Not Found` | Idempotent full update |
| Update specific fields | `PATCH` | `/api/v1/books/{bookId}` | `200 OK` | `400 Bad Request`, `404 Not Found` | E.g., update `availableCopies` only |
| Delete a book | `DELETE` | `/api/v1/books/{bookId}` | `204 No Content` | `404 Not Found`, `409 Conflict` | `409` if book has active unreturned loans |

---

### 🎓 Students (`/students`)
| Action | Method | URL | Success Status | Common Error Statuses | Notes |
|---|---|---|---|---|---|
| List students | `GET` | `/api/v1/students?grade=10` | `200 OK` | `400 Bad Request` | Filter by grade/class |
| Get a student | `GET` | `/api/v1/students/{studentId}` | `200 OK` | `404 Not Found` | Returns student profile |
| Register a student | `POST` | `/api/v1/students` | `201 Created` | `400 Bad Request`, `409 Conflict` | `409` if roll number / email exists |
| Update student details | `PATCH` | `/api/v1/students/{studentId}` | `200 OK` | `400 Bad Request`, `404 Not Found` | Partial update |
| Remove student | `DELETE` | `/api/v1/students/{studentId}` | `204 No Content` | `404 Not Found`, `409 Conflict` | `409` if student still has active loans |
| List student's loans | `GET` | `/api/v1/students/{studentId}/loans?status=BORROWED` | `200 OK` | `404 Not Found` | Sub-resource for loans of one student |

---

### 📖 Loans (`/loans`) — Borrow, Renew & Return
| Action | Method | URL | Success Status | Common Error Statuses | Notes |
|---|---|---|---|---|---|
| List all loans | `GET` | `/api/v1/loans?status=OVERDUE` | `200 OK` | `400 Bad Request` | Librarian view of overdue/active loans |
| Get a loan record | `GET` | `/api/v1/loans/{loanId}` | `200 OK` | `404 Not Found` | Loan details + due date |
| Borrow a book (create loan) | `POST` | `/api/v1/loans` | `201 Created` | `400 Bad Request`, `404 Not Found`, `409 Conflict` | Body: `{"studentId": 12, "bookId": 5}`; `409` if 0 copies available |
| Return or renew a book | `PATCH` | `/api/v1/loans/{loanId}` | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` | Body: `{"status": "RETURNED"}` or `{"dueDate": "2027-01-10"}` |

---

## 3. Sample Request & Response Payloads

### Create Book — `POST /api/v1/books`
Request:
```json
{
  "isbn": "978-0132350884",
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "totalCopies": 4
}
```
Response (`201 Created`, header `Location: /api/v1/books/101`):
```json
{
  "id": 101,
  "isbn": "978-0132350884",
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "totalCopies": 4,
  "availableCopies": 4
}
```

### Standard Error Format (e.g., `409 Conflict` when no copies left)
```json
{
  "timestamp": "2026-12-17T10:30:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "No available copies left for book id 101",
  "path": "/api/v1/loans"
}
```

---

## 4. Design Rules Applied
- **Plural nouns, no verbs in URLs**: `/books`, `/students`, `/loans` (HTTP method expresses the action).
- **Path params for identity, query params for filter/sort/page**: `/books/5` vs `/books?author=Martin&page=0`.
- **Correct HTTP semantics**: `GET` is safe & idempotent; `PUT`/`DELETE` are idempotent; `POST` creates new resources.
- **Accurate status codes**: `200`, `201` (+ `Location`), `204` (empty delete response), `400` (bad input), `404` (missing ID), `409` (business conflict).
