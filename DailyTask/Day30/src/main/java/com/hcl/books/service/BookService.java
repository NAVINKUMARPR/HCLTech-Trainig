package com.hcl.books.service;

import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.CreateBookRequest;
import com.hcl.books.dto.PatchBookRequest;
import com.hcl.books.exception.BookNotFoundException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final Map<Long, BookResponse> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public BookService() {
        seed("Core Java Handbook", "A. Sharma", "978-0132350884", 2022, true);
        seed("Spring Boot Essentials", "R. Nair", "978-0134685991", 2024, true);
        seed("REST API Patterns", "M. Verma", "978-0135166307", 2023, false);
    }

    private void seed(String title, String author, String isbn, int year, boolean available) {
        CreateBookRequest req = new CreateBookRequest();
        req.setTitle(title);
        req.setAuthor(author);
        req.setIsbn(isbn);
        req.setPublishedYear(year);
        req.setAvailable(available);
        create(req);
    }

    public List<BookResponse> search(String title, String author, Boolean available) {
        return store.values().stream()
                .filter(b -> matchesIgnoreCase(b.title(), title))
                .filter(b -> matchesIgnoreCase(b.author(), author))
                .filter(b -> available == null || b.available() == available)
                .sorted(Comparator.comparing(BookResponse::id))
                .toList();
    }

    public BookResponse findById(Long id) {
        BookResponse found = store.get(id);
        if (found == null) {
            throw new BookNotFoundException(id);
        }
        return found;
    }

    public BookResponse create(CreateBookRequest request) {
        long id = idSequence.incrementAndGet();
        boolean isAvailable = request.getAvailable() == null || request.getAvailable();
        BookResponse created = new BookResponse(
                id,
                request.getTitle().trim(),
                request.getAuthor().trim(),
                request.getIsbn().trim(),
                request.getPublishedYear(),
                isAvailable);
        store.put(id, created);
        return created;
    }

    public BookResponse update(Long id, CreateBookRequest request) {
        if (!store.containsKey(id)) {
            throw new BookNotFoundException(id);
        }
        boolean isAvailable = request.getAvailable() == null || request.getAvailable();
        BookResponse updated = new BookResponse(
                id,
                request.getTitle().trim(),
                request.getAuthor().trim(),
                request.getIsbn().trim(),
                request.getPublishedYear(),
                isAvailable);
        store.put(id, updated);
        return updated;
    }

    public BookResponse patch(Long id, PatchBookRequest patch) {
        BookResponse existing = findById(id);
        BookResponse updated = new BookResponse(
                existing.id(),
                patch.getTitle() != null && !patch.getTitle().isBlank() ? patch.getTitle().trim() : existing.title(),
                patch.getAuthor() != null && !patch.getAuthor().isBlank() ? patch.getAuthor().trim() : existing.author(),
                patch.getIsbn() != null && !patch.getIsbn().isBlank() ? patch.getIsbn().trim() : existing.isbn(),
                patch.getPublishedYear() != null ? patch.getPublishedYear() : existing.publishedYear(),
                patch.getAvailable() != null ? patch.getAvailable() : existing.available());
        store.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        if (store.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }

    private boolean matchesIgnoreCase(String value, String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        return value != null && value.toLowerCase().contains(query.trim().toLowerCase());
    }
}
