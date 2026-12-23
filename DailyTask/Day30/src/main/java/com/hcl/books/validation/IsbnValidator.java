package com.hcl.books.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Checks ISBN-10 (mod 11) and ISBN-13 (mod 10) format and checksum.
 */
public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        String normalized = value.replaceAll("[\\s-]+", "");
        if (normalized.length() == 10) {
            return isValidIsbn10(normalized);
        }
        if (normalized.length() == 13) {
            return isValidIsbn13(normalized);
        }
        return false;
    }

    private boolean isValidIsbn10(String isbn) {
        int sum = 0;
        for (int i = 0; i < 10; i++) {
            char ch = isbn.charAt(i);
            int digit;
            if (i == 9 && (ch == 'X' || ch == 'x')) {
                digit = 10;
            } else if (Character.isDigit(ch)) {
                digit = ch - '0';
            } else {
                return false;
            }
            sum += digit * (10 - i);
        }
        return sum % 11 == 0;
    }

    private boolean isValidIsbn13(String isbn) {
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            char ch = isbn.charAt(i);
            if (!Character.isDigit(ch)) {
                return false;
            }
            int digit = ch - '0';
            sum += (i % 2 == 0) ? digit : digit * 3;
        }
        return sum % 10 == 0;
    }
}
