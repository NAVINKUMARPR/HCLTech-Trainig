package com.hcl.library.dto;

import com.hcl.library.entity.Author;
import com.hcl.library.entity.Book;
import java.util.List;

public final class LibraryDtos {

    private LibraryDtos() {
    }

    public record BookDto(
            Long id,
            String title,
            String isbn,
            int publishedYear,
            int availableCopies,
            Long version,
            String authorName) {

        public static BookDto from(Book book) {
            return new BookDto(
                    book.getId(),
                    book.getTitle(),
                    book.getIsbn(),
                    book.getPublishedYear(),
                    book.getAvailableCopies(),
                    book.getVersion(),
                    book.getAuthor().getName());
        }
    }

    public record AuthorWithBooksDto(
            Long id,
            String name,
            String country,
            List<String> bookTitles) {

        public static AuthorWithBooksDto from(Author author) {
            return new AuthorWithBooksDto(
                    author.getId(),
                    author.getName(),
                    author.getCountry(),
                    author.getBooks().stream().map(Book::getTitle).toList());
        }
    }

    public record BorrowResultDto(
            Long loanId,
            Long bookId,
            String bookTitle,
            String borrowerName,
            int remainingCopies,
            Long newVersion) {
    }
}
