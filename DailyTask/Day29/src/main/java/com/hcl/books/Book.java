package com.hcl.books;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@JacksonXmlRootElement(localName = "book")
public class Book {

    private Long id;

    private Long authorId;

    @NotBlank(message = "title is required")
    private String title;

    private String author;

    @NotBlank(message = "isbn is required")
    private String isbn;

    @Min(value = 1900, message = "publishedYear must be >= 1900")
    private int publishedYear;

    private boolean available = true;

    public Book() {
    }

    public Book(Long id, Long authorId, String title, String author, String isbn, int publishedYear, boolean available) {
        this.id = id;
        this.authorId = authorId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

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

    public int getPublishedYear() {
        return publishedYear;
    }

    public void setPublishedYear(int publishedYear) {
        this.publishedYear = publishedYear;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
