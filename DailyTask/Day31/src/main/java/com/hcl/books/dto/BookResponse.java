package com.hcl.books.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Book resource representation")
public record BookResponse(
        @Schema(description = "Unique book ID", example = "1")
        Long id,
        @Schema(description = "Book title", example = "Core Java Handbook")
        String title,
        @Schema(description = "Author name", example = "A. Sharma")
        String author,
        @Schema(description = "ISBN-10 or ISBN-13", example = "978-0132350884")
        String isbn,
        @Schema(description = "Year published", example = "2022")
        int publishedYear,
        @Schema(description = "Availability status", example = "true")
        boolean available) {
}
