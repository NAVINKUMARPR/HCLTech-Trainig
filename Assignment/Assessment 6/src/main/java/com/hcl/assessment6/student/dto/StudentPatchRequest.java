package com.hcl.assessment6.student.dto;

import com.hcl.assessment6.student.entity.StudentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Request payload for partial update (PATCH) of a student record; only non-null fields are updated")
public record StudentPatchRequest(

        @Schema(description = "Updated roll number", example = "CS2026-009")
        @Pattern(
                regexp = "^[A-Z0-9-]{4,20}$",
                message = "Roll number must be 4-20 uppercase letters, digits, or hyphens"
        )
        String rollNumber,

        @Schema(description = "Updated first name", example = "Ananya")
        @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
        @Pattern(regexp = ".*\\S.*", message = "First name must not be blank when provided")
        String firstName,

        @Schema(description = "Updated last name", example = "Verma")
        @Size(min = 1, max = 50, message = "Last name must be between 1 and 50 characters")
        @Pattern(regexp = ".*\\S.*", message = "Last name must not be blank when provided")
        String lastName,

        @Schema(description = "Updated institutional email address", example = "ananya.verma@university.edu")
        @Email(message = "Email must be a valid email address")
        @Size(max = 120, message = "Email must not exceed 120 characters")
        String email,

        @Schema(description = "Updated academic department", example = "Data Science")
        @Size(min = 2, max = 80, message = "Department must be between 2 and 80 characters")
        @Pattern(regexp = ".*\\S.*", message = "Department must not be blank when provided")
        String department,

        @Schema(description = "Updated semester (1 to 8)", example = "6", minimum = "1", maximum = "8")
        @Min(value = 1, message = "Semester must be at least 1")
        @Max(value = 8, message = "Semester must not exceed 8")
        Integer semester,

        @Schema(description = "Updated GPA on a 0.0 to 10.0 scale", example = "9.30", minimum = "0.0", maximum = "10.0")
        @DecimalMin(value = "0.0", message = "GPA must be at least 0.0")
        @DecimalMax(value = "10.0", message = "GPA must not exceed 10.0")
        Double gpa,

        @Schema(description = "Updated date of birth (YYYY-MM-DD)", example = "2004-08-14")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @Schema(description = "Updated enrollment date (YYYY-MM-DD)", example = "2024-08-01")
        @PastOrPresent(message = "Enrollment date cannot be in the future")
        LocalDate enrollmentDate,

        @Schema(description = "Updated enrollment status", example = "GRADUATED")
        StudentStatus status
) {
    public boolean hasAnyField() {
        return rollNumber != null
                || firstName != null
                || lastName != null
                || email != null
                || department != null
                || semester != null
                || gpa != null
                || dateOfBirth != null
                || enrollmentDate != null
                || status != null;
    }
}
