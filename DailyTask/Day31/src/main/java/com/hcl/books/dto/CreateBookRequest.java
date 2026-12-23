package com.hcl.books.dto;

import com.hcl.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload for creating or replacing a book")
public class CreateBookRequest {

    @Schema(description = "Book title", example = "Spring Boot in Practice")
    @NotBlank(message = "title is required")
    @Size(min = 2, max = 120, message = "title must be between 2 and 120 characters")
    private String title;

    @Schema(description = "Primary author name", example = "S. Musib")
    @NotBlank(message = "author is required")
    @Size(min = 2, max = 80, message = "author must be between 2 and 80 characters")
    private String author;

    @Schema(description = "Valid ISBN-10 or ISBN-13 (hyphens optional)", example = "978-1617294945")
    @NotBlank(message = "isbn is required")
    @ValidIsbn
    private String isbn;

    @Schema(description = "Four-digit publication year", example = "2024", minimum = "1900", maximum = "2100")
    @NotNull(message = "publishedYear is required")
    @Min(value = 1900, message = "publishedYear must be >= 1900")
    @Max(value = 2100, message = "publishedYear must be <= 2100")
    private Integer publishedYear;

    @Schema(description = "Whether a copy is currently available to borrow", example = "true")
    private Boolean available = Boolean.TRUE;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getPublishedYear() {
        return publishedYear;
    }

    public void setPublishedYear(Integer publishedYear) {
        this.publishedYear = publishedYear;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
}
