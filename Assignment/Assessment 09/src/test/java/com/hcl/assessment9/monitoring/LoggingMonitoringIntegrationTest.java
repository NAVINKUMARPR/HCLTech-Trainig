package com.hcl.assessment9.monitoring;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.assessment9.monitoring.dto.RegisterAccountRequest;
import com.hcl.assessment9.monitoring.dto.TokenRequest;
import com.hcl.assessment9.monitoring.logging.CorrelationIdFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class LoggingMonitoringIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldPropagateCorrelationIdAndMaskPiiAndPasswordOnRegistration(CapturedOutput output) throws Exception {
        RegisterAccountRequest req = new RegisterAccountRequest(
                "student01", "student01@example.com", "+91-98765-43210", "SuperSecretPass@99"
        );

        mockMvc.perform(post("/api/accounts/register")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-reg-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-reg-001"))
                .andExpect(jsonPath("$.emailMasked").value("s***@example.com"));

        assertThat(output.getOut())
                .contains("corrId=req-reg-001")
                .contains("INFO")
                .contains("s***@example.com")
                .contains("***3210")
                .doesNotContain("SuperSecretPass@99")
                .doesNotContain("student01@example.com")
                .doesNotContain("98765-43210");
    }

    @Test
    void shouldNeverLogPasswordOrRawTokenWhenIssuingToken(CapturedOutput output) throws Exception {
        TokenRequest req = new TokenRequest("demo-user", "DemoPass@123!");

        MvcResult result = mockMvc.perform(post("/api/auth/token")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-tok-002")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        String rawToken = body.get("accessToken").asText();

        assertThat(output.getOut())
                .contains("corrId=req-tok-002")
                .contains("[REDACTED_TOKEN]")
                .doesNotContain("DemoPass@123!")
                .doesNotContain(rawToken);
    }

    @Test
    void shouldLogValidationFailureAtWarnWithoutLeakingRejectedPassword(CapturedOutput output) throws Exception {
        String invalidJson = """
                {"username":"ab","email":"bad-email","phone":"9999999999","password":"short"}
                """;

        mockMvc.perform(post("/api/accounts/register")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-val-003")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.correlationId").value("req-val-003"));

        assertThat(output.getOut())
                .contains("WARN")
                .contains("corrId=req-val-003")
                .contains("Validation failed")
                .doesNotContain("bad-email")
                .doesNotContain("short");
    }

    @Test
    void shouldLogServiceFailureAtErrorAndHideStackTraceFromClient(CapturedOutput output) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/orders/ORD-FAIL")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-err-004"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.correlationId").value("req-err-004"))
                .andReturn();

        assertThat(result.getResponse().getContentAsString())
                .doesNotContain("SocketTimeoutException")
                .doesNotContain("at com.hcl.");

        assertThat(output.getOut())
                .contains("ERROR")
                .contains("corrId=req-err-004")
                .contains("Downstream service failure")
                .contains("SocketTimeoutException");
    }

    @Test
    void shouldLogNotFoundAtWarnAndReplaceInvalidCorrelationId(CapturedOutput output) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/orders/ORD-9999")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "bad id with spaces\r\nFAKE"))
                .andExpect(status().isNotFound())
                .andExpect(header().exists(CorrelationIdFilter.CORRELATION_ID_HEADER))
                .andReturn();

        String generatedId = result.getResponse().getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER);
        assertThat(generatedId).isNotBlank().doesNotContain("\r").doesNotContain("\n").doesNotContain("FAKE");

        assertThat(output.getOut())
                .contains("Replaced invalid incoming correlation ID header")
                .contains("WARN")
                .contains("Order not found orderId=ORD-9999");
    }

    @Test
    void shouldExposeOnlySafeActuatorEndpoints() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());

        // Sensitive endpoints must NOT be exposed
        mockMvc.perform(get("/actuator/env"))
                .andExpect(status().isNotFound());
    }
}
