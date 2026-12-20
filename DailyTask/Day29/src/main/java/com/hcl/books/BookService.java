package com.hcl.books;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * In-memory storage for authors and books.
 */
@Service
public class BookService {

    private final Map<Long, Author> authors = new ConcurrentHashMap<>();
    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong authorIdSeq = new AtomicLong(0);
    private final AtomicLong bookIdSeq = new AtomicLong(0);

    public BookService() {
        Author a1 = addAuthor("A. Sharma", "India");
        Author a2 = addAuthor("R. Nair", "India");
        Author a3 = addAuthor("M. Verma", "Canada");

        create(new Book(null, a1.getId(), "Core Java Handbook", null, "978-0000000001", 2022, true));
        create(new Book(null, a2.getId(), "Spring Boot Essentials", null, "978-0000000002", 2024, true));
        create(new Book(null, a2.getId(), "Reactive Java Basics", null, "978-0000000005", 2025, true));
        create(new Book(null, a3.getId(), "REST API Patterns", null, "978-0000000003", 2023, false));
    }

    private Author addAuthor(String name, String country) {
        long id = authorIdSeq.incrementAndGet();
        Author author = new Author(id, name, country);
        authors.put(id, author);
        return author;
    }

    public List<Author> findAllAuthors() {
        return authors.values().stream()
                .sorted(Comparator.comparing(Author::getId))
                .toList();
    }

    public Optional<Author> findAuthorById(Long id) {
        return Optional.ofNullable(authors.get(id));
    }

    public Optional<List<Book>> findBooksByAuthorId(Long authorId) {
        if (!authors.containsKey(authorId)) {
            return Optional.empty();
        }
        List<Book> result = books.values().stream()
                .filter(b -> authorId.equals(b.getAuthorId()))
                .sorted(Comparator.comparing(Book::getId))
                .toList();
        return Optional.of(result);
    }

    public List<Book> search(String title, String author, Boolean available) {
        return books.values().stream()
                .filter(book -> matchesIgnoreCase(book.getTitle(), title))
                .filter(book -> matchesIgnoreCase(book.getAuthor(), author))
                .filter(book -> available == null || book.isAvailable() == available)
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    public Book create(Book input) {
        Author resolvedAuthor = resolveAuthor(input.getAuthorId(), input.getAuthor());
        long id = bookIdSeq.incrementAndGet();
        Book created = new Book(
                id,
                resolvedAuthor != null ? resolvedAuthor.getId() : null,
                input.getTitle(),
                resolvedAuthor != null ? resolvedAuthor.getName() : input.getAuthor(),
                input.getIsbn(),
                input.getPublishedYear(),
                input.isAvailable());
        books.put(id, created);
        return created;
    }

    public Optional<Book> update(Long id, Book input) {
        if (!books.containsKey(id)) {
            return Optional.empty();
        }
        Author resolvedAuthor = resolveAuthor(input.getAuthorId(), input.getAuthor());
        Book updated = new Book(
                id,
                resolvedAuthor != null ? resolvedAuthor.getId() : null,
                input.getTitle(),
                resolvedAuthor != null ? resolvedAuthor.getName() : input.getAuthor(),
                input.getIsbn(),
                input.getPublishedYear(),
                input.isAvailable());
        books.put(id, updated);
        return Optional.of(updated);
    }

    public Optional<Book> patch(Long id, BookPatchRequest patch) {
        Book existing = books.get(id);
        if (existing == null) {
            return Optional.empty();
        }
        if (patch.getTitle() != null && !patch.getTitle().isBlank()) {
            existing.setTitle(patch.getTitle());
        }
        if (patch.getAuthorId() != null) {
            Author author = authors.get(patch.getAuthorId());
            if (author == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author not found: " + patch.getAuthorId());
            }
            existing.setAuthorId(author.getId());
            existing.setAuthor(author.getName());
        }
        if (patch.getIsbn() != null && !patch.getIsbn().isBlank()) {
            existing.setIsbn(patch.getIsbn());
        }
        if (patch.getPublishedYear() != null) {
            if (patch.getPublishedYear() < 1900) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "publishedYear must be >= 1900");
            }
            existing.setPublishedYear(patch.getPublishedYear());
        }
        if (patch.getAvailable() != null) {
            existing.setAvailable(patch.getAvailable());
        }
        return Optional.of(existing);
    }

    public boolean delete(Long id) {
        return books.remove(id) != null;
    }

    private Author resolveAuthor(Long authorId, String authorName) {
        if (authorId != null) {
            Author found = authors.get(authorId);
            if (found == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Author not found: " + authorId);
            }
            return found;
        }
        if (authorName != null && !authorName.isBlank()) {
            return authors.values().stream()
                    .filter(a -> a.getName().equalsIgnoreCase(authorName.trim()))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    private boolean matchesIgnoreCase(String value, String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }
}
