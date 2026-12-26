package com.hcl.library.service;

import com.hcl.library.dto.LibraryDtos.AuthorWithBooksDto;
import com.hcl.library.dto.LibraryDtos.BookDto;
import com.hcl.library.dto.LibraryDtos.BorrowResultDto;
import com.hcl.library.entity.Author;
import com.hcl.library.entity.Book;
import com.hcl.library.entity.LoanRecord;
import com.hcl.library.repository.AuthorRepository;
import com.hcl.library.repository.BookRepository;
import com.hcl.library.repository.LoanRecordRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LibraryService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final LoanRecordRepository loanRecordRepository;
    private final EntityManager entityManager;

    public LibraryService(
            AuthorRepository authorRepository,
            BookRepository bookRepository,
            LoanRecordRepository loanRecordRepository,
            EntityManager entityManager) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.loanRecordRepository = loanRecordRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public Page<BookDto> listBooks(Pageable pageable) {
        return bookRepository.findAllBy(pageable).map(BookDto::from);
    }

    /**
     * Naive approach: triggers 1 query for authors + N queries for each author's lazy books.
     */
    @Transactional(readOnly = true)
    public List<AuthorWithBooksDto> listAuthorsWithBooksNaiveNPlusOne() {
        List<Author> authors = authorRepository.findAll();
        return authors.stream().map(AuthorWithBooksDto::from).toList();
    }

    /**
     * Fixed approach: uses LEFT JOIN FETCH to load all authors and books in 1 SQL query.
     */
    @Transactional(readOnly = true)
    public List<AuthorWithBooksDto> listAuthorsWithBooksFetchJoin() {
        return authorRepository.findAllWithBooks().stream()
                .map(AuthorWithBooksDto::from)
                .toList();
    }

    /**
     * Transactional borrow: decrements copies and creates a LoanRecord atomically.
     * Any runtime exception (e.g., simulateFailure=true) rolls back BOTH changes.
     */
    @Transactional
    public BorrowResultDto borrowBook(Long bookId, String borrowerName, boolean simulateFailure) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found: " + bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No available copies left for book: " + book.getTitle());
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        Book savedBook = bookRepository.saveAndFlush(book);

        LoanRecord loan = loanRecordRepository.saveAndFlush(new LoanRecord(savedBook.getId(), borrowerName));

        if (simulateFailure) {
            throw new IllegalStateException("Simulated downstream failure — rolling back borrow transaction");
        }

        return new BorrowResultDto(
                loan.getId(),
                savedBook.getId(),
                savedBook.getTitle(),
                loan.getBorrowerName(),
                savedBook.getAvailableCopies(),
                savedBook.getVersion());
    }

    /**
     * Demonstrates @Version optimistic locking:
     * Two detached copies of the same Book are loaded at version V.
     * First update succeeds (version V -> V+1); second save with stale version V throws ObjectOptimisticLockingFailureException.
     */
    public void triggerOptimisticLockConflict(Long bookId) {
        Book txA = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found: " + bookId));
        Book txB = bookRepository.findById(bookId)
                .orElseThrow(() -> new EntityNotFoundException("Book not found: " + bookId));

        // Transaction A updates copies and commits -> increments @Version
        txA.setAvailableCopies(txA.getAvailableCopies() + 1);
        bookRepository.saveAndFlush(txA);

        // Transaction B still holds old @Version -> throws ObjectOptimisticLockingFailureException
        txB.setAvailableCopies(txB.getAvailableCopies() + 2);
        bookRepository.saveAndFlush(txB);
    }

    public Statistics hibernateStatistics() {
        return entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
    }
}
