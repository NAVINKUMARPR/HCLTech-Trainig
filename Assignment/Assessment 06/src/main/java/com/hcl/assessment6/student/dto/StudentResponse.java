package com.hcl.assessment6.student.dto;

import com.hcl.assessment6.student.entity.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Student record representation returned by the API")
public record StudentResponse(
        @Schema(description = "Database-generated student ID", example = "1")
        Long id,

        @Schema(description = "Unique university roll number", example = "CS2026-001")
        String rollNumber,

        @Schema(description = "Student first name", example = "Aarav")
        String firstName,

        @Schema(description = "Student last name", example = "Mehta")
        String lastName,

        @Schema(description = "Institutional email address", example = "aarav.mehta@university.edu")
        String email,

        @Schema(description = "Academic department", example = "Computer Science")
        String department,

        @Schema(description = "Current semester", example = "6")
        Integer semester,

        @Schema(description = "Cumulative GPA (0.0 - 10.0)", example = "9.12")
        Double gpa,

        @Schema(description = "Date of birth", example = "2004-05-19")
        LocalDate dateOfBirth,

        @Schema(description = "Enrollment date", example = "2023-08-01")
        LocalDate enrollmentDate,

        @Schema(description = "Current enrollment status", example = "ACTIVE")
        StudentStatus status,

        @Schema(description = "Record creation timestamp (UTC)", example = "2026-12-16T15:30:00Z")
        Instant createdAt,

        @Schema(description = "Record last-updated timestamp (UTC)", example = "2026-12-16T15:35:00Z")
        Instant updatedAt
) {
}
