package com.hcl.assessment6.student.config;

import com.hcl.assessment6.student.entity.Student;
import com.hcl.assessment6.student.entity.StudentStatus;
import com.hcl.assessment6.student.repository.StudentRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedInitialStudents(StudentRepository studentRepository) {
        return args -> {
            if (studentRepository.count() > 0) {
                return;
            }

            Student first = buildStudent(
                    "CS2026-001",
                    "Aarav",
                    "Mehta",
                    "aarav.mehta@university.edu",
                    "Computer Science",
                    6,
                    9.12,
                    LocalDate.of(2004, 5, 19),
                    LocalDate.of(2023, 8, 1),
                    StudentStatus.ACTIVE);

            Student second = buildStudent(
                    "EC2026-002",
                    "Diya",
                    "Nair",
                    "diya.nair@university.edu",
                    "Electronics",
                    4,
                    8.74,
                    LocalDate.of(2005, 1, 27),
                    LocalDate.of(2024, 8, 1),
                    StudentStatus.ACTIVE);

            Student third = buildStudent(
                    "ME2025-003",
                    "Rohan",
                    "Kulkarni",
                    "rohan.kulkarni@university.edu",
                    "Mechanical Engineering",
                    8,
                    8.40,
                    LocalDate.of(2003, 11, 8),
                    LocalDate.of(2022, 8, 1),
                    StudentStatus.GRADUATED);

            studentRepository.saveAll(List.of(first, second, third));
        };
    }

    private Student buildStudent(
            String rollNumber,
            String firstName,
            String lastName,
            String email,
            String department,
            int semester,
            double gpa,
            LocalDate dateOfBirth,
            LocalDate enrollmentDate,
            StudentStatus status) {
        Student student = new Student();
        student.setRollNumber(rollNumber);
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setDepartment(department);
        student.setSemester(semester);
        student.setGpa(gpa);
        student.setDateOfBirth(dateOfBirth);
        student.setEnrollmentDate(enrollmentDate);
        student.setStatus(status);
        return student;
    }
}
