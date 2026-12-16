package com.hcl.assessment6.student.dto;

import com.hcl.assessment6.student.entity.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Request payload for full replacement (PUT) of an existing student record")
public record StudentUpdateRequest(

        @Schema(description = "Unique university roll number", example = "CS2026-004")
        @NotBlank(message = "Roll number is required")
        @Pattern(
                regexp = "^[A-Z0-9-]{4,20}$",
                message = "Roll number must be 4-20 uppercase letters, digits, or hyphens"
        )
        String rollNumber,

        @Schema(description = "Student first name", example = "Ananya")
        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
        String firstName,

        @Schema(description = "Student last name", example = "Sharma")
        @NotBlank(message = "Last name is required")
        @Size(min = 1, max = 50, message = "Last name must be between 1 and 50 characters")
        String lastName,

        @Schema(description = "Unique institutional email address", example = "ananya.sharma@university.edu")
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 120, message = "Email must not exceed 120 characters")
        String email,

        @Schema(description = "Academic department", example = "Computer Science & AI")
        @NotBlank(message = "Department is required")
        @Size(min = 2, max = 80, message = "Department must be between 2 and 80 characters")
        String department,

        @Schema(description = "Current semester (1 to 8)", example = "6", minimum = "1", maximum = "8")
        @NotNull(message = "Semester is required")
        @Min(value = 1, message = "Semester must be at least 1")
        @Max(value = 8, message = "Semester must not exceed 8")
        Integer semester,

        @Schema(description = "Cumulative GPA on a 0.0 to 10.0 scale", example = "9.15", minimum = "0.0", maximum = "10.0")
        @NotNull(message = "GPA is required")
        @DecimalMin(value = "0.0", message = "GPA must be at least 0.0")
        @DecimalMax(value = "10.0", message = "GPA must not exceed 10.0")
        Double gpa,

        @Schema(description = "Date of birth (YYYY-MM-DD)", example = "2004-08-14")
        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @Schema(description = "Enrollment date (YYYY-MM-DD)", example = "2024-08-01")
        @NotNull(message = "Enrollment date is required")
        @PastOrPresent(message = "Enrollment date cannot be in the future")
        LocalDate enrollmentDate,

        @Schema(description = "Enrollment status", example = "ACTIVE")
        @NotNull(message = "Status is required for full update")
        StudentStatus status
) {
}
