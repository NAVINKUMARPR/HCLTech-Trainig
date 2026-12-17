package com.hcl.books;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

/**
 * In-memory storage and search operations for books.
 */
@Service
public class BookService {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public BookService() {
        create(new Book(null, "Core Java Handbook", "A. Sharma", "978-0000000001", 2022, true));
        create(new Book(null, "Spring Boot Essentials", "R. Nair", "978-0000000002", 2024, true));
        create(new Book(null, "REST API Patterns", "M. Verma", "978-0000000003", 2023, false));
    }

    public List<Book> search(String title, String author, Boolean available) {
        return store.values().stream()
                .filter(book -> matchesIgnoreCase(book.getTitle(), title))
                .filter(book -> matchesIgnoreCase(book.getAuthor(), author))
                .filter(book -> available == null || book.isAvailable() == available)
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Book create(Book input) {
        long id = idSequence.incrementAndGet();
        Book created = new Book(
                id,
                input.getTitle(),
                input.getAuthor(),
                input.getIsbn(),
                input.getPublishedYear(),
                input.isAvailable());
        store.put(id, created);
        return created;
    }

    public Optional<Book> update(Long id, Book input) {
        Book existing = store.get(id);
        if (existing == null) {
            return Optional.empty();
        }
        Book updated = new Book(
                id,
                input.getTitle(),
                input.getAuthor(),
                input.getIsbn(),
                input.getPublishedYear(),
                input.isAvailable());
        store.put(id, updated);
        return Optional.of(updated);
    }

    public boolean delete(Long id) {
        return store.remove(id) != null;
    }

    private boolean matchesIgnoreCase(String value, String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }
}
