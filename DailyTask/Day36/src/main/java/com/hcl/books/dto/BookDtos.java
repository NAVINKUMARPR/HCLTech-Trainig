package com.hcl.books.dto;

import com.hcl.books.entity.Book;
import jakarta.validation.constraints.NotBlank;

public final class BookDtos {

    private BookDtos() {
    }

    public record CreateBookRequest(
            @NotBlank(message = "title is required") String title,
            @NotBlank(message = "author is required") String author,
            @NotBlank(message = "isbn is required") String isbn) {
    }

    public record BookResponse(Long id, String title, String author, String isbn) {
        public static BookResponse from(Book book) {
            return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn());
        }
    }
}
