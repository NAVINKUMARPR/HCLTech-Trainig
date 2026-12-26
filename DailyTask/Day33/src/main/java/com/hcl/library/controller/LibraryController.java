package com.hcl.library.controller;

import com.hcl.library.dto.LibraryDtos.AuthorWithBooksDto;
import com.hcl.library.dto.LibraryDtos.BookDto;
import com.hcl.library.dto.LibraryDtos.BorrowResultDto;
import com.hcl.library.entity.LoanRecord;
import com.hcl.library.repository.LoanRecordRepository;
import com.hcl.library.service.LibraryService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LibraryController {

    private final LibraryService libraryService;
    private final LoanRecordRepository loanRecordRepository;

    public LibraryController(LibraryService libraryService, LoanRecordRepository loanRecordRepository) {
        this.libraryService = libraryService;
        this.loanRecordRepository = loanRecordRepository;
    }

    // Paginated & sorted books: e.g., GET /api/books?page=0&size=2&sort=title,asc
    @GetMapping("/books")
    public Page<BookDto> getBooks(@PageableDefault(size = 3, sort = "id") Pageable pageable) {
        return libraryService.listBooks(pageable);
    }

    // N+1 fixed with JOIN FETCH
    @GetMapping("/authors/with-books")
    public List<AuthorWithBooksDto> getAuthorsWithBooks() {
        return libraryService.listAuthorsWithBooksFetchJoin();
    }

    // Transactional borrow (pass ?fail=true to verify rollback)
    @PostMapping("/books/{id}/borrow")
    public ResponseEntity<BorrowResultDto> borrowBook(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Alice") String borrower,
            @RequestParam(defaultValue = "false") boolean fail) {
        return ResponseEntity.ok(libraryService.borrowBook(id, borrower, fail));
    }

    @GetMapping("/loans")
    public List<LoanRecord> getLoans() {
        return loanRecordRepository.findAll();
    }

    // Triggers @Version conflict -> 409 Conflict ProblemDetail
    @PostMapping("/books/{id}/demo-version-conflict")
    public ResponseEntity<Void> demoVersionConflict(@PathVariable Long id) {
        libraryService.triggerOptimisticLockConflict(id);
        return ResponseEntity.ok().build();
    }
}
