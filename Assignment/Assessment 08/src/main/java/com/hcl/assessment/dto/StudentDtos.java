package com.hcl.assessment.dto;

import com.hcl.assessment.entity.Student;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class StudentDtos {

    private StudentDtos() {
    }

    public record CreateStudentRequest(
            @NotBlank(message = "rollNumber is required")
            @Size(min = 2, max = 30, message = "rollNumber must be between 2 and 30 characters")
            String rollNumber,
            @NotBlank(message = "name is required")
            @Size(min = 2, max = 100, message = "name must be between 2 and 100 characters")
            String name,
            @NotNull(message = "marks is required")
            @Min(value = 0, message = "marks must be >= 0")
            @Max(value = 100, message = "marks must be <= 100")
            Integer marks) {
    }

    public record UpdateMarksRequest(
            @NotNull(message = "marks is required")
            @Min(value = 0, message = "marks must be >= 0")
            @Max(value = 100, message = "marks must be <= 100")
            Integer marks) {
    }

    public record StudentResponse(
            Long id,
            String rollNumber,
            String name,
            int marks,
            String grade) {

        public static StudentResponse from(Student student) {
            return new StudentResponse(
                    student.getId(),
                    student.getRollNumber(),
                    student.getName(),
                    student.getMarks(),
                    student.getGrade());
        }
    }

    public record GradePreviewResponse(int marks, String grade, boolean passing) {
    }
}
