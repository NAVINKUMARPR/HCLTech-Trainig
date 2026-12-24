package com.hcl.books.repository;

import com.hcl.books.entity.Book;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Derived query: Spring Data generates WHERE LOWER(author) LIKE LOWER('%author%')
    List<Book> findByAuthorContainingIgnoreCase(String author);

    // Derived query for title search
    List<Book> findByTitleContainingIgnoreCase(String title);

    boolean existsByIsbn(String isbn);

    // Custom JPQL @Query: available books published on or after minYear
    @Query("""
            SELECT b FROM Book b
            WHERE b.available = true AND b.publishedYear >= :minYear
            ORDER BY b.publishedYear DESC, b.id ASC
            """)
    List<Book> findAvailablePublishedFrom(@Param("minYear") int minYear);
}
