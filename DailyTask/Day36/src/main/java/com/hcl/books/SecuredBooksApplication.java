package com.hcl.books;

import com.hcl.books.entity.AppUser;
import com.hcl.books.entity.Book;
import com.hcl.books.repository.AppUserRepository;
import com.hcl.books.repository.BookRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class SecuredBooksApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecuredBooksApplication.class, args);
    }

    @Bean
    CommandLineRunner seedUsersAndBooks(
            AppUserRepository userRepository,
            BookRepository bookRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.saveAll(List.of(
                        new AppUser("user", passwordEncoder.encode("user123"), "USER"),
                        new AppUser("admin", passwordEncoder.encode("admin123"), "ADMIN")));
            }
            if (bookRepository.count() == 0) {
                bookRepository.saveAll(List.of(
                        new Book("Core Java Handbook", "A. Sharma", "978-0132350884"),
                        new Book("Spring Security Guide", "R. Nair", "978-0134685991")));
            }
        };
    }
}
