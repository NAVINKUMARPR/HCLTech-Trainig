# Day 33: JPA Relationships, Pagination, `JOIN FETCH` (N+1 Fix), `@Transactional` Rollback & `@Version`

## 📌 Summary
A clean Spring Boot + Spring Data JPA (H2) lab demonstrating:
1. **`Author` ↔ `Book` Bidirectional Relationship** (`@OneToMany` + `@ManyToOne` with `FetchType.LAZY`)
2. **Paginated & Sorted Listing** (`Pageable` / `Page<BookDto>` at `GET /api/books?page=0&size=2&sort=title,asc`)
3. **Fixing N+1 Queries with `LEFT JOIN FETCH`** (`AuthorRepository.findAllWithBooks()` drops 4 SQL queries down to 1)
4. **Transactional `borrowBook` with Rollback on Failure** (`@Transactional` rolls back both `availableCopies` decrement and `LoanRecord` insert if an exception occurs)
5. **Optimistic Locking Conflict with `@Version`** (`ObjectOptimisticLockingFailureException` mapped to `409 Conflict` `ProblemDetail`)

---

## 📁 Files

```text
DailyTask/Day33/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── resources/application.properties
    │   └── java/com/hcl/library/
    │       ├── LibraryJpaApplication.java            # Seeds 3 authors & 5 books
    │       ├── entity/
    │       │   ├── Author.java                       # @OneToMany(mappedBy = "author")
    │       │   ├── Book.java                         # @ManyToOne + @Version
    │       │   └── LoanRecord.java                   # Tracks borrow transactions
    │       ├── repository/
    │       │   ├── AuthorRepository.java             # LEFT JOIN FETCH a.books
    │       │   ├── BookRepository.java               # Page<Book> + @EntityGraph
    │       │   └── LoanRecordRepository.java
    │       ├── dto/LibraryDtos.java
    │       ├── service/LibraryService.java           # N+1 vs fetch join, borrow, @Version demo
    │       ├── controller/LibraryController.java
    │       └── exception/GlobalExceptionHandler.java # 404, 422 rollback, 409 @Version conflict
    └── test/java/com/hcl/library/
        └── Day33LabTest.java                         # Verifies all 4 core scenarios
```

---

## 🧠 Quick Revise Notes

### 1. Author ↔ Book Relationship
- **Owning side**: `Book` holds `@ManyToOne(fetch = FetchType.LAZY)` + `@JoinColumn(name = "author_id")` (foreign key column).
- **Inverse side**: `Author` holds `@OneToMany(mappedBy = "author", fetch = FetchType.LAZY)`.
- Helper method `author.addBook(book)` keeps both sides in sync in memory.

### 2. N+1 Problem & `JOIN FETCH` Fix
- **N+1 problem**: Calling `authorRepository.findAll()` runs `1` query for `3` authors, then accessing `author.getBooks()` runs `3` more queries (`1 + 3 = 4` queries).
- **Fix**: `@Query("SELECT DISTINCT a FROM Author a LEFT JOIN FETCH a.books ORDER BY a.id")` loads all authors and their books in **`1` single SQL `LEFT JOIN` query**.

### 3. Pagination & Sorting (`Pageable`)
- `GET /api/books?page=0&size=2&sort=title,asc` returns a `Page<BookDto>` with `content`, `totalElements`, `totalPages`, and `number`.

### 4. `@Transactional` Rollback
- `@Transactional` wraps `borrowBook(bookId, borrower, simulateFailure)` so decrementing `availableCopies` and saving `LoanRecord` succeed or fail together.
- On `RuntimeException` (`fail=true`), Hibernate rolls back both database writes.

### 5. `@Version` Optimistic Locking
- `Book` has `@Version private Long version;`.
- Hibernate runs `UPDATE books SET ..., version = version + 1 WHERE id = ? AND version = ?`.
- If another transaction already bumped `version`, `0` rows match and Spring throws `ObjectOptimisticLockingFailureException` → **`409 Conflict`**.

---

## 🛠️ How to Run & Test

```powershell
cd "d:\HCLTech\DailyTask\Day33"
mvn test
```

Or start the web server (`http://localhost:8080`):
```powershell
mvn spring-boot:run
```
Try:
- `GET http://localhost:8080/api/books?page=0&size=2&sort=title,asc`
- `GET http://localhost:8080/api/authors/with-books`
- `POST http://localhost:8080/api/books/1/borrow?borrower=Alice&fail=true` (returns `422`, copies unchanged)
- `POST http://localhost:8080/api/books/1/borrow?borrower=Alice&fail=false` (returns `200`, decrements copies & saves loan)
- `POST http://localhost:8080/api/books/1/demo-version-conflict` (returns `409 Conflict`)
