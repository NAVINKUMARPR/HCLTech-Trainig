package com.hcl.assessment.exception;

public class DuplicateRollNumberException extends RuntimeException {

    public DuplicateRollNumberException(String rollNumber) {
        super("Roll number already exists: " + rollNumber);
    }
}
