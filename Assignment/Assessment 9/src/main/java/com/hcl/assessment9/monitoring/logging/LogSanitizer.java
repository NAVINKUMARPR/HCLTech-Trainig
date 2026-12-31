package com.hcl.assessment9.monitoring.logging;

import java.util.regex.Pattern;

/**
 * Utility for sanitizing values before writing them to SLF4J diagnostic logs.
 * Prevents leaking passwords, tokens, unnecessary PII, and CRLF log injection.
 */
public final class LogSanitizer {

    private static final Pattern CONTROL_CHARS = Pattern.compile("[\\r\\n\\t]");
    private static final Pattern BEARER_TOKEN = Pattern.compile("(?i)Bearer\\s+[A-Za-z0-9\\-._~+/]+=*");
    private static final Pattern SECRET_KV = Pattern.compile(
            "(?i)(password|passwd|pwd|secret|token|api[-_]?key|authorization)\\s*([=:])\\s*[^\\s,;\"'}]+"
    );

    private LogSanitizer() {
    }

    /**
     * Strips control characters (CRLF injection protection) and redacts embedded tokens or secrets.
     */
    public static String sanitize(String input) {
        if (input == null) {
            return "<null>";
        }
        String singleLine = CONTROL_CHARS.matcher(input).replaceAll("_").trim();
        String noBearer = BEARER_TOKEN.matcher(singleLine).replaceAll("Bearer [REDACTED]");
        return SECRET_KV.matcher(noBearer).replaceAll("$1$2[REDACTED]");
    }

    /**
     * Masks an email address so only the first character and domain remain visible (e.g. a***@example.com).
     */
    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "<empty>";
        }
        String clean = CONTROL_CHARS.matcher(email.trim()).replaceAll("");
        int atIndex = clean.indexOf('@');
        if (atIndex <= 0 || atIndex == clean.length() - 1) {
            return "[REDACTED_EMAIL]";
        }
        return clean.charAt(0) + "***" + clean.substring(atIndex);
    }

    /**
     * Masks a phone number, keeping only the last 4 digits for support correlation.
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return "<none>";
        }
        String digits = phone.replaceAll("\\D", "");
        if (digits.length() < 4) {
            return "[REDACTED_PHONE]";
        }
        return "***" + digits.substring(digits.length() - 4);
    }

    /**
     * Never logs token values; returns a safe redacted marker.
     */
    public static String redactToken(String token) {
        if (token == null || token.isBlank()) {
            return "<none>";
        }
        return "[REDACTED_TOKEN]";
    }
}
