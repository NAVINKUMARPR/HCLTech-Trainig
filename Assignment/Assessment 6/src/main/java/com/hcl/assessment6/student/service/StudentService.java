package com.hcl.assessment6.student.service;

import com.hcl.assessment6.student.dto.StudentCreateRequest;
import com.hcl.assessment6.student.dto.StudentPatchRequest;
import com.hcl.assessment6.student.dto.StudentResponse;
import com.hcl.assessment6.student.dto.StudentUpdateRequest;
import com.hcl.assessment6.student.entity.StudentStatus;
import java.util.List;

public interface StudentService {

    List<StudentResponse> getAllStudents(String department, StudentStatus status);

    StudentResponse getStudentById(Long id);

    StudentResponse getStudentByRollNumber(String rollNumber);

    StudentResponse createStudent(StudentCreateRequest request);

    StudentResponse updateStudent(Long id, StudentUpdateRequest request);

    StudentResponse patchStudent(Long id, StudentPatchRequest request);

    void deleteStudent(Long id);
}
