package com.hcl.books.service;

import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.CreateBookRequest;
import com.hcl.books.entity.Book;
import com.hcl.books.exception.BookNotFoundException;
import com.hcl.books.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> findBooks(String author, String title) {
        List<Book> books;
        if (author != null && !author.isBlank()) {
            books = bookRepository.findByAuthorContainingIgnoreCase(author.trim());
        } else if (title != null && !title.isBlank()) {
            books = bookRepository.findByTitleContainingIgnoreCase(title.trim());
        } else {
            books = bookRepository.findAll();
        }
        return books.stream().map(BookResponse::from).toList();
    }

    public List<BookResponse> findRecentAvailable(int minYear) {
        return bookRepository.findAvailablePublishedFrom(minYear).stream()
                .map(BookResponse::from)
                .toList();
    }

    public BookResponse findById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        return BookResponse.from(book);
    }

    @Transactional
    public BookResponse create(CreateBookRequest request) {
        boolean available = request.getAvailable() == null || request.getAvailable();
        Book book = new Book(
                request.getTitle().trim(),
                request.getAuthor().trim(),
                request.getIsbn().trim(),
                request.getPublishedYear(),
                available);
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse update(Long id, CreateBookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        book.setTitle(request.getTitle().trim());
        book.setAuthor(request.getAuthor().trim());
        book.setIsbn(request.getIsbn().trim());
        book.setPublishedYear(request.getPublishedYear());
        book.setAvailable(request.getAvailable() == null || request.getAvailable());
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }
}
