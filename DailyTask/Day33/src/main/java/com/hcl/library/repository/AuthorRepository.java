package com.hcl.library.repository;

import com.hcl.library.entity.Author;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    // Fetch join loads authors and their books in 1 SQL query (fixes N+1)
    @Query("SELECT DISTINCT a FROM Author a LEFT JOIN FETCH a.books ORDER BY a.id")
    List<Author> findAllWithBooks();
}
