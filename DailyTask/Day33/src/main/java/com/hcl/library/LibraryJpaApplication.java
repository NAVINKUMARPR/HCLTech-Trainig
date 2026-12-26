package com.hcl.library;

import com.hcl.library.entity.Author;
import com.hcl.library.entity.Book;
import com.hcl.library.repository.AuthorRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LibraryJpaApplication {

    public static void main(String[] args) {
        SpringApplication.run(LibraryJpaApplication.class, args);
    }

    @Bean
    CommandLineRunner seedLibraryData(AuthorRepository authorRepository) {
        return args -> {
            if (authorRepository.count() > 0) {
                return;
            }
            Author a1 = new Author("A. Sharma", "India");
            a1.addBook(new Book("Core Java Handbook", "978-0132350884", 2022, 3));
            a1.addBook(new Book("Concurrency Basics", "978-0134685991", 2023, 2));

            Author a2 = new Author("R. Nair", "India");
            a2.addBook(new Book("Spring Boot Essentials", "978-0135166307", 2024, 4));
            a2.addBook(new Book("JPA & Hibernate Notes", "978-1617294945", 2025, 2));

            Author a3 = new Author("M. Verma", "Canada");
            a3.addBook(new Book("REST API Patterns", "978-0306406157", 2021, 1));

            authorRepository.saveAll(List.of(a1, a2, a3));
        };
    }
}
