package com.manuflow.auth.exception;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception exception) {
        HttpStatus status = exception instanceof org.springframework.web.server.ResponseStatusException rse
            ? HttpStatus.valueOf(rse.getStatusCode().value())
            : HttpStatus.INTERNAL_SERVER_ERROR;
        Map<String, String> body = new HashMap<>();
        body.put("message", status == HttpStatus.UNAUTHORIZED ? "Invalid username or password" : exception.getMessage());
        return ResponseEntity.status(status).body(body);
    }
}
