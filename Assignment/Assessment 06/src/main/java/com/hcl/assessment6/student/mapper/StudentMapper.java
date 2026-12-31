package com.hcl.assessment6.student.mapper;

import com.hcl.assessment6.student.dto.StudentCreateRequest;
import com.hcl.assessment6.student.dto.StudentPatchRequest;
import com.hcl.assessment6.student.dto.StudentResponse;
import com.hcl.assessment6.student.dto.StudentUpdateRequest;
import com.hcl.assessment6.student.entity.Student;
import com.hcl.assessment6.student.entity.StudentStatus;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public Student toEntity(StudentCreateRequest request) {
        Student student = new Student();
        student.setRollNumber(request.rollNumber().trim().toUpperCase());
        student.setFirstName(request.firstName().trim());
        student.setLastName(request.lastName().trim());
        student.setEmail(request.email().trim().toLowerCase());
        student.setDepartment(request.department().trim());
        student.setSemester(request.semester());
        student.setGpa(request.gpa());
        student.setDateOfBirth(request.dateOfBirth());
        student.setEnrollmentDate(request.enrollmentDate());
        student.setStatus(request.status() != null ? request.status() : StudentStatus.ACTIVE);
        return student;
    }

    public void applyUpdate(Student student, StudentUpdateRequest request) {
        student.setRollNumber(request.rollNumber().trim().toUpperCase());
        student.setFirstName(request.firstName().trim());
        student.setLastName(request.lastName().trim());
        student.setEmail(request.email().trim().toLowerCase());
        student.setDepartment(request.department().trim());
        student.setSemester(request.semester());
        student.setGpa(request.gpa());
        student.setDateOfBirth(request.dateOfBirth());
        student.setEnrollmentDate(request.enrollmentDate());
        student.setStatus(request.status());
    }

    public void applyPatch(Student student, StudentPatchRequest request) {
        if (request.rollNumber() != null) {
            student.setRollNumber(request.rollNumber().trim().toUpperCase());
        }
        if (request.firstName() != null) {
            student.setFirstName(request.firstName().trim());
        }
        if (request.lastName() != null) {
            student.setLastName(request.lastName().trim());
        }
        if (request.email() != null) {
            student.setEmail(request.email().trim().toLowerCase());
        }
        if (request.department() != null) {
            student.setDepartment(request.department().trim());
        }
        if (request.semester() != null) {
            student.setSemester(request.semester());
        }
        if (request.gpa() != null) {
            student.setGpa(request.gpa());
        }
        if (request.dateOfBirth() != null) {
            student.setDateOfBirth(request.dateOfBirth());
        }
        if (request.enrollmentDate() != null) {
            student.setEnrollmentDate(request.enrollmentDate());
        }
        if (request.status() != null) {
            student.setStatus(request.status());
        }
    }

    public StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getRollNumber(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getDepartment(),
                student.getSemester(),
                student.getGpa(),
                student.getDateOfBirth(),
                student.getEnrollmentDate(),
                student.getStatus(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }
}
