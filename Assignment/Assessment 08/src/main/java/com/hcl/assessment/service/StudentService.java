package com.hcl.assessment.service;

import com.hcl.assessment.dto.StudentDtos.CreateStudentRequest;
import com.hcl.assessment.dto.StudentDtos.StudentResponse;
import com.hcl.assessment.entity.Student;
import com.hcl.assessment.exception.DuplicateRollNumberException;
import com.hcl.assessment.exception.StudentNotFoundException;
import com.hcl.assessment.repository.StudentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeCalculator gradeCalculator;

    public StudentService(StudentRepository studentRepository, GradeCalculator gradeCalculator) {
        this.studentRepository = studentRepository;
        this.gradeCalculator = gradeCalculator;
    }

    public List<StudentResponse> listStudents() {
        return studentRepository.findAll().stream()
                .map(StudentResponse::from)
                .toList();
    }

    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        return StudentResponse.from(student);
    }

    @Transactional
    public StudentResponse registerStudent(CreateStudentRequest request) {
        String roll = request.rollNumber().trim().toUpperCase();
        if (studentRepository.existsByRollNumber(roll)) {
            throw new DuplicateRollNumberException(roll);
        }
        String grade = gradeCalculator.calculateGrade(request.marks());
        Student student = new Student(roll, request.name().trim(), request.marks(), grade);
        return StudentResponse.from(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse updateMarks(Long id, int newMarks) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        student.setMarks(newMarks);
        student.setGrade(gradeCalculator.calculateGrade(newMarks));
        return StudentResponse.from(studentRepository.save(student));
    }
}
