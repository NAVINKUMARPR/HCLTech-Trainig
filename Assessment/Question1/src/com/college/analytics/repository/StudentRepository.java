package com.college.analytics.repository;

import com.college.analytics.model.Student;
import java.util.List;
import java.util.Optional;

public class StudentRepository {

    private static final List<Student> STUDENTS = List.of(
            new Student(101, "Arun", "CSE", 5, 85, 90, 80),
            new Student(102, "Bala", "IT", 5, 70, 75, 80),
            new Student(103, "Charan", "ECE", 5, 90, 95, 92),
            new Student(104, "Deepak", "CSE", 5, 65, 70, 68),
            new Student(105, "Ezhil", "IT", 5, 88, 82, 91),
            new Student(106, "Gokul", "MECH", 5, 60, 65, 70),
            new Student(107, "Hari", "ECE", 5, 95, 92, 98),
            new Student(108, "Kiran", "CSE", 5, 78, 80, 75),
            new Student(109, "Manoj", "IT", 5, 92, 89, 94),
            new Student(110, "Praveen", "MECH", 5, 72, 68, 75)
    );

    public List<Student> getAllStudents() {
        return STUDENTS;
    }

    public Optional<Student> findById(int studentId) {
        return STUDENTS.stream()
                .filter(student -> student.getStudentId() == studentId)
                .findFirst();
    }
}
