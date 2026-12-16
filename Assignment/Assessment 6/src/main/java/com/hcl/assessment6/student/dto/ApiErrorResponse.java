package com.hcl.assessment6.student.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema(description = "Standardized error payload returned by centralized exception handling")
public record ApiErrorResponse(
        @Schema(description = "UTC timestamp when the error occurred", example = "2026-12-16T15:40:00Z")
        Instant timestamp,

        @Schema(description = "HTTP status code", example = "400")
        int status,

        @Schema(description = "HTTP reason phrase", example = "Bad Request")
        String error,

        @Schema(description = "Human-readable error summary", example = "Validation failed for one or more request fields")
        String message,

        @Schema(description = "Request URI path", example = "/api/v1/students")
        String path,

        @Schema(description = "Field-level validation error messages keyed by field name")
        Map<String, String> fieldErrors
) {
}
