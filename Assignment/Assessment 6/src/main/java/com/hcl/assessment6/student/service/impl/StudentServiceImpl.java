package com.hcl.assessment6.student.service.impl;

import com.hcl.assessment6.student.dto.StudentCreateRequest;
import com.hcl.assessment6.student.dto.StudentPatchRequest;
import com.hcl.assessment6.student.dto.StudentResponse;
import com.hcl.assessment6.student.dto.StudentUpdateRequest;
import com.hcl.assessment6.student.entity.Student;
import com.hcl.assessment6.student.entity.StudentStatus;
import com.hcl.assessment6.student.exception.DuplicateResourceException;
import com.hcl.assessment6.student.exception.EmptyPatchRequestException;
import com.hcl.assessment6.student.exception.ResourceNotFoundException;
import com.hcl.assessment6.student.mapper.StudentMapper;
import com.hcl.assessment6.student.repository.StudentRepository;
import com.hcl.assessment6.student.service.StudentService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    public StudentServiceImpl(StudentRepository studentRepository, StudentMapper studentMapper) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
    }

    @Override
    public List<StudentResponse> getAllStudents(String department, StudentStatus status) {
        boolean hasDepartment = StringUtils.hasText(department);
        List<Student> students;

        if (hasDepartment && status != null) {
            students = studentRepository.findByDepartmentIgnoreCaseAndStatus(department.trim(), status);
        } else if (hasDepartment) {
            students = studentRepository.findByDepartmentIgnoreCase(department.trim());
        } else if (status != null) {
            students = studentRepository.findByStatus(status);
        } else {
            students = studentRepository.findAll();
        }

        return students.stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    @Override
    public StudentResponse getStudentById(Long id) {
        return studentMapper.toResponse(findStudentOrThrow(id));
    }

    @Override
    public StudentResponse getStudentByRollNumber(String rollNumber) {
        Student student = studentRepository.findByRollNumberIgnoreCase(rollNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with roll number: " + rollNumber));
        return studentMapper.toResponse(student);
    }

    @Override
    @Transactional
    public StudentResponse createStudent(StudentCreateRequest request) {
        String normalizedRoll = request.rollNumber().trim();
        String normalizedEmail = request.email().trim();

        if (studentRepository.existsByRollNumberIgnoreCase(normalizedRoll)) {
            throw new DuplicateResourceException(
                    "A student with roll number '" + normalizedRoll + "' already exists");
        }
        if (studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException(
                    "A student with email '" + normalizedEmail + "' already exists");
        }

        Student saved = studentRepository.save(studentMapper.toEntity(request));
        return studentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentUpdateRequest request) {
        Student existing = findStudentOrThrow(id);
        validateUniquenessForUpdate(id, request.rollNumber(), request.email());

        studentMapper.applyUpdate(existing, request);
        Student saved = studentRepository.save(existing);
        return studentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public StudentResponse patchStudent(Long id, StudentPatchRequest request) {
        if (request == null || !request.hasAnyField()) {
            throw new EmptyPatchRequestException("At least one field must be provided for a PATCH update");
        }

        Student existing = findStudentOrThrow(id);
        validateUniquenessForUpdate(id, request.rollNumber(), request.email());

        studentMapper.applyPatch(existing, request);
        Student saved = studentRepository.save(existing);
        return studentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student existing = findStudentOrThrow(id);
        studentRepository.delete(existing);
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    private void validateUniquenessForUpdate(Long id, String rollNumber, String email) {
        if (rollNumber != null && studentRepository.existsByRollNumberIgnoreCaseAndIdNot(rollNumber.trim(), id)) {
            throw new DuplicateResourceException(
                    "Another student with roll number '" + rollNumber.trim() + "' already exists");
        }
        if (email != null && studentRepository.existsByEmailIgnoreCaseAndIdNot(email.trim(), id)) {
            throw new DuplicateResourceException(
                    "Another student with email '" + email.trim() + "' already exists");
        }
    }
}
