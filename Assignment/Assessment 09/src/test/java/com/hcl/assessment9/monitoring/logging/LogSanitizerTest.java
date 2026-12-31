package com.hcl.assessment9.monitoring.logging;

import com.hcl.assessment9.monitoring.dto.RegisterAccountRequest;
import com.hcl.assessment9.monitoring.dto.TokenRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LogSanitizerTest {

    @Test
    void shouldMaskEmailAddressSafely() {
        assertThat(LogSanitizer.maskEmail("alice@example.com")).isEqualTo("a***@example.com");
        assertThat(LogSanitizer.maskEmail("invalid-email")).isEqualTo("[REDACTED_EMAIL]");
        assertThat(LogSanitizer.maskEmail("")).isEqualTo("<empty>");
    }

    @Test
    void shouldMaskPhoneNumberKeepingLastFourDigits() {
        assertThat(LogSanitizer.maskPhone("+91-98765-43210")).isEqualTo("***3210");
        assertThat(LogSanitizer.maskPhone("12")).isEqualTo("[REDACTED_PHONE]");
        assertThat(LogSanitizer.maskPhone(null)).isEqualTo("<none>");
    }

    @Test
    void shouldRedactBearerTokensSecretsAndStripCrlf() {
        String raw = "line1\r\nAuthorization: Bearer eyJhbGciOiJIUzI1NiJ9.abc.def password=MySecret123!";
        String clean = LogSanitizer.sanitize(raw);

        assertThat(clean).doesNotContain("\r").doesNotContain("\n");
        assertThat(clean).doesNotContain("eyJhbGciOiJIUzI1NiJ9");
        assertThat(clean).doesNotContain("MySecret123!");
        assertThat(clean).contains("[REDACTED]");
    }

    @Test
    void shouldRedactTokenValue() {
        assertThat(LogSanitizer.redactToken("test-tok-123456")).isEqualTo("[REDACTED_TOKEN]");
        assertThat(LogSanitizer.redactToken("")).isEqualTo("<none>");
    }

    @Test
    void dtosShouldNotExposeSecretsInToString() {
        RegisterAccountRequest reg = new RegisterAccountRequest(
                "alice", "alice@example.com", "9876543210", "TopSecret@123"
        );
        assertThat(reg.toString())
                .doesNotContain("TopSecret@123")
                .doesNotContain("alice@example.com")
                .doesNotContain("9876543210")
                .contains("[REDACTED]");

        TokenRequest tok = new TokenRequest("demo-user", "DemoPass@123!");
        assertThat(tok.toString())
                .doesNotContain("DemoPass@123!")
                .contains("[REDACTED]");
    }
}
