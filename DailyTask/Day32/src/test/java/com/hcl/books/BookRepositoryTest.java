package com.hcl.books;

import com.hcl.books.entity.Book;
import com.hcl.books.repository.BookRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    void flywaySeedAndQueriesWork() {
        // Verifies Flyway V1 + V2 ran and Hibernate ddl-auto=validate passed
        assertThat(bookRepository.findAll()).hasSize(3);

        // Derived query: findByAuthorContainingIgnoreCase
        List<Book> byAuthor = bookRepository.findByAuthorContainingIgnoreCase("nair");
        assertThat(byAuthor)
                .hasSize(1)
                .extracting(Book::getTitle)
                .containsExactly("Spring Boot Essentials");

        // Custom @Query: available books published from 2023 onward
        List<Book> recentAvailable = bookRepository.findAvailablePublishedFrom(2023);
        assertThat(recentAvailable)
                .hasSize(1)
                .extracting(Book::getTitle)
                .containsExactly("Spring Boot Essentials");
    }
}
