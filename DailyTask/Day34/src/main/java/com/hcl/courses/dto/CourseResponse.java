package com.hcl.courses.dto;

import com.hcl.courses.entity.Course;
import java.math.BigDecimal;

public record CourseResponse(
        Long id,
        String courseCode,
        String title,
        String instructor,
        int credits,
        BigDecimal fee,
        boolean active) {

    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCourseCode(),
                course.getTitle(),
                course.getInstructor(),
                course.getCredits(),
                course.getFee(),
                course.isActive());
    }
}
