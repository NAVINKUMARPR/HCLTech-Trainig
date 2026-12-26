package com.hcl.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "loan_records")
public class LoanRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long bookId;

    @Column(nullable = false, length = 100)
    private String borrowerName;

    @Column(nullable = false)
    private Instant borrowedAt = Instant.now();

    public LoanRecord() {
    }

    public LoanRecord(Long bookId, String borrowerName) {
        this.bookId = bookId;
        this.borrowerName = borrowerName;
    }

    public Long getId() {
        return id;
    }

    public Long getBookId() {
        return bookId;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public Instant getBorrowedAt() {
        return borrowedAt;
    }
}
