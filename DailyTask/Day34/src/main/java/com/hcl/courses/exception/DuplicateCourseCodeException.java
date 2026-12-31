package com.hcl.courses.exception;

public class DuplicateCourseCodeException extends RuntimeException {

    public DuplicateCourseCodeException(String code) {
        super("Course code already exists: " + code);
    }
}
