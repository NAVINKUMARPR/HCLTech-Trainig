package com.hcl.books.dto;

/**
 * Response DTO representing a stored book.
 */
public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        int publishedYear,
        boolean available) {
}
