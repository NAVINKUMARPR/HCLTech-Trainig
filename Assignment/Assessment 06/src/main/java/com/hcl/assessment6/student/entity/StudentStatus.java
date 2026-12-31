package com.hcl.assessment6.student.entity;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Academic enrollment status of a student")
public enum StudentStatus {
    ACTIVE,
    INACTIVE,
    GRADUATED,
    SUSPENDED
}
