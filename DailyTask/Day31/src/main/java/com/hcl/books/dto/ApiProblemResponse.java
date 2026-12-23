package com.hcl.books.dto;

import com.hcl.books.exception.GlobalExceptionHandler.FieldErrorDetail;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "RFC 9457 ProblemDetail response for validation and domain errors")
public record ApiProblemResponse(
        @Schema(description = "Problem type URI", example = "urn:problem-type:validation-error")
        String type,
        @Schema(description = "Short error summary", example = "Validation Error")
        String title,
        @Schema(description = "HTTP status code", example = "400")
        int status,
        @Schema(description = "Human-readable error detail", example = "Request validation failed")
        String detail,
        @Schema(description = "Request URI that triggered the error", format = "uri", example = "https://api.example.com/api/books")
        String instance,
        @Schema(description = "UTC timestamp", example = "2026-12-23T03:20:00Z")
        String timestamp,
        @Schema(description = "List of field validation errors (present on 400 validation failures)")
        List<FieldErrorDetail> errors) {
}
