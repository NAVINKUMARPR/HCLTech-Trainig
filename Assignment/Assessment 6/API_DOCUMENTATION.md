# API Documentation — Student Record Management Service

- **OpenAPI Version**: 3.1.0 (generated dynamically by SpringDoc OpenAPI)
- **Live OpenAPI JSON**: `GET /v3/api-docs` (exported snapshot in [openapi-spec.json](openapi-spec.json))
- **Swagger UI**: `GET /swagger-ui.html`
- **Base Path**: `/api/v1/students`

---

## 1. Schemas & Validation Rules

### `StudentCreateRequest` (`POST`) & `StudentUpdateRequest` (`PUT`)
| Field | Type | Validation Constraints | Example |
| :--- | :--- | :--- | :--- |
| `rollNumber` | `string` | `@NotBlank`, `@Pattern("^[A-Z0-9-]{4,20}$")` | `"CS2026-004"` |
| `firstName` | `string` | `@NotBlank`, `@Size(min=2, max=50)` | `"Ananya"` |
| `lastName` | `string` | `@NotBlank`, `@Size(min=1, max=50)` | `"Sharma"` |
| `email` | `string` | `@NotBlank`, `@Email`, `@Size(max=120)` | `"ananya.sharma@university.edu"` |
| `department` | `string` | `@NotBlank`, `@Size(min=2, max=80)` | `"Computer Science"` |
| `semester` | `integer` | `@NotNull`, `@Min(1)`, `@Max(8)` | `5` |
| `gpa` | `number` | `@NotNull`, `@DecimalMin("0.0")`, `@DecimalMax("10.0")` | `8.95` |
| `dateOfBirth` | `string (date)` | `@NotNull`, `@Past` | `"2004-08-14"` |
| `enrollmentDate` | `string (date)` | `@NotNull`, `@PastOrPresent` | `"2024-08-01"` |
| `status` | `enum` | Optional on `POST` (defaults to `ACTIVE`), `@NotNull` on `PUT` (`ACTIVE`, `INACTIVE`, `GRADUATED`, `SUSPENDED`) | `"ACTIVE"` |

### `StudentPatchRequest` (`PATCH`)
All fields are optional; any provided non-null field must satisfy its validation constraints (`@Pattern`, `@Size`, `@Email`, `@Min`/`@Max`, `@DecimalMin`/`@DecimalMax`, `@Past`, `@PastOrPresent`). An empty JSON body `{}` is rejected with `400 Bad Request`.

### `StudentResponse`
```json
{
  "id": 4,
  "rollNumber": "CS2026-004",
  "firstName": "Ananya",
  "lastName": "Sharma",
  "email": "ananya.sharma@university.edu",
  "department": "Computer Science",
  "semester": 5,
  "gpa": 8.95,
  "dateOfBirth": "2004-08-14",
  "enrollmentDate": "2024-08-01",
  "status": "ACTIVE",
  "createdAt": "2026-12-16T15:45:00Z",
  "updatedAt": "2026-12-16T15:45:00Z"
}
```

### `ApiErrorResponse` (`@ControllerAdvice`)
```json
{
  "timestamp": "2026-12-16T15:45:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/v1/students",
  "fieldErrors": {
    "rollNumber": "Roll number must be 4-20 uppercase letters, digits, or hyphens",
    "email": "Email must be a valid email address"
  }
}
```

---

## 2. Endpoint Reference

### `GET /api/v1/students`
Lists all students with optional query parameters `department` and `status`.
- **200 OK**: JSON array of `StudentResponse`.
- **400 Bad Request**: Invalid `status` enum value.

### `GET /api/v1/students/{id}`
Fetches a student by numeric ID.
- **200 OK**: `StudentResponse`.
- **400 Bad Request**: Non-numeric ID.
- **404 Not Found**: `ApiErrorResponse` when ID does not exist.

### `GET /api/v1/students/roll/{rollNumber}`
Fetches a student by roll number (case-insensitive).
- **200 OK**: `StudentResponse`.
- **404 Not Found**: `ApiErrorResponse` when roll number does not exist.

### `POST /api/v1/students`
Creates a new student record after `@Valid` Bean Validation and uniqueness checks.
- **201 Created**: `StudentResponse` + `Location: .../api/v1/students/{id}` header.
- **400 Bad Request**: Bean validation or malformed JSON error.
- **409 Conflict**: Duplicate `rollNumber` or `email`.

### `PUT /api/v1/students/{id}`
Replaces all mutable fields of an existing student record.
- **200 OK**: Updated `StudentResponse`.
- **400 Bad Request**: Bean validation or malformed JSON error.
- **404 Not Found**: Student ID does not exist.
- **409 Conflict**: `rollNumber` or `email` belongs to another student.

### `PATCH /api/v1/students/{id}`
Partially updates only the non-null fields in `StudentPatchRequest`.
- **200 OK**: Updated `StudentResponse`.
- **400 Bad Request**: Empty patch payload or field validation failure.
- **404 Not Found**: Student ID does not exist.
- **409 Conflict**: `rollNumber` or `email` belongs to another student.

### `DELETE /api/v1/students/{id}`
Deletes an existing student record.
- **204 No Content**: Empty body.
- **404 Not Found**: Student ID does not exist.
