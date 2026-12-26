package com.hcl.library;

import com.hcl.library.dto.LibraryDtos.AuthorWithBooksDto;
import com.hcl.library.dto.LibraryDtos.BookDto;
import com.hcl.library.dto.LibraryDtos.BorrowResultDto;
import com.hcl.library.entity.Book;
import com.hcl.library.repository.BookRepository;
import com.hcl.library.repository.LoanRecordRepository;
import com.hcl.library.service.LibraryService;
import java.util.List;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class Day33LabTest {

    @Autowired
    private LibraryService libraryService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private LoanRecordRepository loanRecordRepository;

    @Test
    void paginationAndSortingWorks() {
        Page<BookDto> page = libraryService.listBooks(
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "title")));

        assertThat(page.getTotalElements()).isEqualTo(5);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getContent())
                .extracting(BookDto::title)
                .containsExactly("Concurrency Basics", "Core Java Handbook");
    }

    @Test
    void fetchJoinFixesNPlusOneQuery() {
        Statistics stats = libraryService.hibernateStatistics();

        // 1) Naive N+1: 1 query for 3 authors + 3 queries for books = 4 SQL statements
        stats.clear();
        List<AuthorWithBooksDto> naive = libraryService.listAuthorsWithBooksNaiveNPlusOne();
        long naiveQueries = stats.getPrepareStatementCount();

        // 2) Fetch join: 1 single LEFT JOIN FETCH SQL statement
        stats.clear();
        List<AuthorWithBooksDto> fixed = libraryService.listAuthorsWithBooksFetchJoin();
        long fetchJoinQueries = stats.getPrepareStatementCount();

        assertThat(naive).hasSize(3);
        assertThat(fixed).hasSize(3);
        assertThat(naiveQueries).isEqualTo(4);
        assertThat(fetchJoinQueries).isEqualTo(1);
    }

    @Test
    void borrowRollsBackOnFailureAndCommitsOnSuccess() {
        Book target = bookRepository.findAll().getFirst();
        int initialCopies = target.getAvailableCopies();
        long initialLoans = loanRecordRepository.count();

        // 1) Failure mid-transaction rolls back BOTH book copy decrement and LoanRecord insert
        assertThatThrownBy(() -> libraryService.borrowBook(target.getId(), "Bob", true))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("rolling back");

        assertThat(bookRepository.findById(target.getId()).orElseThrow().getAvailableCopies())
                .isEqualTo(initialCopies);
        assertThat(loanRecordRepository.count()).isEqualTo(initialLoans);

        // 2) Successful borrow decrements copies and persists LoanRecord
        BorrowResultDto result = libraryService.borrowBook(target.getId(), "Alice", false);
        assertThat(result.remainingCopies()).isEqualTo(initialCopies - 1);
        assertThat(loanRecordRepository.count()).isEqualTo(initialLoans + 1);
    }

    @Test
    void optimisticLockVersionConflictThrowsException() {
        Long bookId = bookRepository.findAll().getLast().getId();

        assertThatThrownBy(() -> libraryService.triggerOptimisticLockConflict(bookId))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }
}
