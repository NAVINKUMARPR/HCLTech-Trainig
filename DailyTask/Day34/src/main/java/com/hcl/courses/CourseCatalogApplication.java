package com.hcl.courses;

import com.hcl.courses.entity.Course;
import com.hcl.courses.repository.CourseRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CourseCatalogApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourseCatalogApplication.class, args);
    }

    @Bean
    CommandLineRunner seedCourses(CourseRepository courseRepository) {
        return args -> {
            if (courseRepository.count() > 0) {
                return;
            }
            courseRepository.saveAll(List.of(
                    new Course("CS-101", "Java Foundations", "A. Sharma", 4, new BigDecimal("199.00"), true),
                    new Course("CS-202", "Spring Boot APIs", "R. Nair", 5, new BigDecimal("249.00"), true)
            ));
        };
    }
}
