package com.hcl.books.dto;

import com.hcl.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

@Schema(description = "Partial update payload; omitted/null fields remain unchanged")
public class PatchBookRequest {

    @Schema(description = "Updated book title", example = "Spring Boot in Practice (2nd Ed)")
    @Size(min = 2, max = 120, message = "title must be between 2 and 120 characters")
    private String title;

    @Schema(description = "Updated author name", example = "S. Musib")
    @Size(min = 2, max = 80, message = "author must be between 2 and 80 characters")
    private String author;

    @Schema(description = "Updated valid ISBN-10 or ISBN-13", example = "978-0134685991")
    @ValidIsbn
    private String isbn;

    @Schema(description = "Updated publication year", example = "2025")
    @Min(value = 1900, message = "publishedYear must be >= 1900")
    @Max(value = 2100, message = "publishedYear must be <= 2100")
    private Integer publishedYear;

    @Schema(description = "Updated availability flag", example = "false")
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
