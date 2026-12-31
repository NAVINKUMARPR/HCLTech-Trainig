package com.hcl.courses.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class CourseRequest {

    @NotBlank(message = "courseCode is required")
    @Pattern(regexp = "^[A-Z]{2,5}-\\d{3}$", message = "courseCode must match pattern like CS-101")
    private String courseCode;

    @NotBlank(message = "title is required")
    @Size(min = 3, max = 120, message = "title must be between 3 and 120 characters")
    private String title;

    @NotBlank(message = "instructor is required")
    @Size(min = 2, max = 80, message = "instructor must be between 2 and 80 characters")
    private String instructor;

    @NotNull(message = "credits is required")
    @Min(value = 1, message = "credits must be >= 1")
    @Max(value = 10, message = "credits must be <= 10")
    private Integer credits;

    @NotNull(message = "fee is required")
    @DecimalMin(value = "0.00", message = "fee must be >= 0.00")
    private BigDecimal fee;

    private Boolean active = Boolean.TRUE;

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
