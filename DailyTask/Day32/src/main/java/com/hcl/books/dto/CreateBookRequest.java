package com.hcl.books.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateBookRequest {

    @NotBlank(message = "title is required")
    @Size(min = 2, max = 150)
    private String title;

    @NotBlank(message = "author is required")
    @Size(min = 2, max = 100)
    private String author;

    @NotBlank(message = "isbn is required")
    @Size(min = 10, max = 20)
    private String isbn;

    @NotNull(message = "publishedYear is required")
    @Min(1900)
    @Max(2100)
    private Integer publishedYear;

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
