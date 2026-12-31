package com.hcl.assessment.controller;

import com.hcl.assessment.dto.StudentDtos.CreateStudentRequest;
import com.hcl.assessment.dto.StudentDtos.GradePreviewResponse;
import com.hcl.assessment.dto.StudentDtos.StudentResponse;
import com.hcl.assessment.dto.StudentDtos.UpdateMarksRequest;
import com.hcl.assessment.service.GradeCalculator;
import com.hcl.assessment.service.StudentService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final GradeCalculator gradeCalculator;

    public StudentController(StudentService studentService, GradeCalculator gradeCalculator) {
        this.studentService = studentService;
        this.gradeCalculator = gradeCalculator;
    }

    @GetMapping
    public List<StudentResponse> listStudents() {
        return studentService.listStudents();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @PostMapping
    public ResponseEntity<StudentResponse> registerStudent(
            @Valid @RequestBody CreateStudentRequest request) {
        StudentResponse created = studentService.registerStudent(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}/marks")
    public ResponseEntity<StudentResponse> updateMarks(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMarksRequest request) {
        return ResponseEntity.ok(studentService.updateMarks(id, request.marks()));
    }

    @GetMapping("/grade-preview")
    public GradePreviewResponse previewGrade(@RequestParam int marks) {
        return new GradePreviewResponse(
                marks,
                gradeCalculator.calculateGrade(marks),
                gradeCalculator.isPassing(marks));
    }
}
