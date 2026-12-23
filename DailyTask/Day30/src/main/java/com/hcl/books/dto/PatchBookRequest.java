package com.hcl.books.dto;

import com.hcl.books.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * Validated request DTO for partial updates (PATCH).
 * Null fields are left unchanged; provided fields are validated.
 */
public class PatchBookRequest {

    @Size(min = 2, max = 120, message = "title must be between 2 and 120 characters")
    private String title;

    @Size(min = 2, max = 80, message = "author must be between 2 and 80 characters")
    private String author;

    @ValidIsbn
    private String isbn;

    @Min(value = 1900, message = "publishedYear must be >= 1900")
    @Max(value = 2100, message = "publishedYear must be <= 2100")
    private Integer publishedYear;

    private Boolean available;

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
