# Day 32: Books API with MySQL, Spring Data JPA, `@Query` & Flyway

## 📌 Summary
Connects the Books API to **MySQL** using **Spring Data JPA** and **Flyway** migrations:
- **JPA `@Entity` (`Book`)** mapped to the `books` table
- **`BookRepository` (`JpaRepository<Book, Long>`)** with:
  - Derived query: `findByAuthorContainingIgnoreCase(String author)`
  - Derived query: `findByTitleContainingIgnoreCase(String title)`
  - Custom JPQL `@Query`: `findAvailablePublishedFrom(@Param("minYear") int minYear)`
- **Flyway SQL migrations** (`V1__create_books_table.sql` + `V2__seed_books.sql`) with `spring.jpa.hibernate.ddl-auto=validate`

---

## 📁 Files

```text
DailyTask/Day32/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── resources/
    │   │   ├── application.properties
    │   │   └── db/migration/
    │   │       ├── V1__create_books_table.sql
    │   │       └── V2__seed_books.sql
    │   └── java/com/hcl/books/
    │       ├── BooksApiApplication.java
    │       ├── entity/Book.java
    │       ├── repository/BookRepository.java
    │       ├── dto/
    │       │   ├── CreateBookRequest.java
    │       │   └── BookResponse.java
    │       ├── exception/
    │       │   ├── BookNotFoundException.java
    │       │   └── GlobalExceptionHandler.java
    │       ├── service/BookService.java
    │       └── controller/BookController.java
    └── test/
        ├── resources/application-test.properties
        └── java/com/hcl/books/BookRepositoryTest.java
```

---

## 🧠 Quick Revise Notes

### 1. Flyway + `ddl-auto=validate`
- **Flyway** creates and versions the database schema (`flyway_schema_history` tracks applied `V1__...`, `V2__...` scripts).
- **`spring.jpa.hibernate.ddl-auto=validate`** ensures Hibernate checks that `Book.java` matches the Flyway table without mutating the schema itself.
- With Spring Boot 3.x + MySQL 8, include both `flyway-core` and `flyway-mysql`.

### 2. Derived Query vs `@Query`
| Type | Method | Generated / Executed Query |
|---|---|---|
| Derived query | `findByAuthorContainingIgnoreCase(String author)` | `WHERE LOWER(author) LIKE LOWER('%author%')` |
| Custom JPQL `@Query` | `findAvailablePublishedFrom(@Param("minYear") int minYear)` | `SELECT b FROM Book b WHERE b.available = true AND b.publishedYear >= :minYear ORDER BY b.publishedYear DESC, b.id ASC` |

### 3. Endpoints
- `GET /api/books` — all books
- `GET /api/books?author=nair` — runs `findByAuthorContainingIgnoreCase`
- `GET /api/books?title=spring` — runs `findByTitleContainingIgnoreCase`
- `GET /api/books/recent-available?minYear=2023` — runs `@Query` `findAvailablePublishedFrom`
- `GET /api/books/{id}`, `POST /api/books` (`201` + `Location`), `PUT /api/books/{id}`, `DELETE /api/books/{id}` (`204`)

---

## 🛠️ How to Run

### 1. Run Automated Verification Test (H2 MySQL mode + Flyway)
```powershell
cd "d:\HCLTech\DailyTask\Day32"
mvn test
```

### 2. Run Against Local MySQL (`MySQL80`)
Set your MySQL credentials via environment variables (defaults to `root` / empty password) and start the app; `books_db` will be auto-created if missing and Flyway will run `V1` and `V2`:
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
cd "d:\HCLTech\DailyTask\Day32"
mvn spring-boot:run
```

---

## 🚀 Push to GitHub

From `d:\HCLTech`:
```powershell
git add DailyTask/Day32
git commit -m "Add Day 32 - Books API with MySQL, JPA Repository, @Query & Flyway"
git push origin main
```
