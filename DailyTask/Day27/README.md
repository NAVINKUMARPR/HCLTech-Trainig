# Day 27: REST API Design Review — School Library & Endpoint Critique

## 📌 Summary
An on-paper REST API design and review covering:
1. **School Library REST API** (`books`, `students`, `loans`) with clean URLs, HTTP methods, request/response formats, and status codes.
2. **Critique & Fix of 10 Badly Designed Endpoints** (starting from `GET /deleteBook?id=5` and 9 other real-world REST anti-patterns).

---

## 📁 Files

```text
DailyTask/Day27/
├── 01_school_library_api_design.md         # Complete School Library REST API spec
├── 02_bad_endpoints_critique_and_fixes.md  # 10 bad endpoints, why they fail & fixes
└── README.md                               # Quick revision notes & Git push steps
```

---

## 🧠 Quick Revise Cheat Sheet

### 1. Golden Rules of REST URLs
- **Use plural nouns, not verbs**: `/api/v1/books`, `/api/v1/students`, `/api/v1/loans`.
- **Let HTTP methods express the action**: `GET` (read), `POST` (create), `PUT` (full replace), `PATCH` (partial update), `DELETE` (remove).
- **Path params for resource identity, query params for filtering/pagination**:
  - Identity: `/books/5`
  - Filter/Page: `/books?author=Martin&available=true&page=0&size=10`
- **Keep URLs lowercase (`kebab-case`)** and limit nesting to at most 1 level (`/students/{id}/loans`).
- **Never put passwords/tokens in URL query parameters** (use `POST` body over HTTPS).

### 2. HTTP Methods Cheat Sheet
| Method | Purpose | Safe? | Idempotent? | Typical Success Code |
|---|---|---|---|---|
| `GET` | Read resource(s) | Yes | Yes | `200 OK` |
| `POST` | Create new resource | No | No | `201 Created` (+ `Location` header) |
| `PUT` | Full replacement | No | Yes | `200 OK` / `204 No Content` |
| `PATCH` | Partial update | No | Usually No* | `200 OK` |
| `DELETE` | Delete resource | No | Yes | `204 No Content` |

*\*`PATCH` with absolute field sets like `{"status": "RETURNED"}` behaves idempotently, whereas increment patches do not.*

### 3. Essential HTTP Status Codes
- `200 OK` — Successful `GET`, `PUT`, or `PATCH`
- `201 Created` — Successful `POST` that created a resource
- `204 No Content` — Successful `DELETE` (no body returned)
- `400 Bad Request` — Validation failure or malformed JSON
- `401 Unauthorized` / `403 Forbidden` — Missing auth vs. insufficient permission
- `404 Not Found` — Resource ID does not exist
- `409 Conflict` — Business conflict (duplicate ISBN, 0 copies available to borrow)

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day27
git commit -m "Add Day 27 - School Library REST API Design & Bad Endpoint Critique"
git push origin main
```
