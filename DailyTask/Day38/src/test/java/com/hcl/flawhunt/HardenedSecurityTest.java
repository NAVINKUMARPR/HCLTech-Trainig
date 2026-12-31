package com.hcl.flawhunt;

import com.hcl.flawhunt.security.HardenedJwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HardenedSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private HardenedJwtService jwtService;

    @Test
    void denyByDefaultBlocksUnlistedEndpoints() throws Exception {
        mockMvc.perform(get("/api/internal/debug"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist("Set-Cookie"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void specificDeleteAndAdminRulesCannotBeBypassedByUser() throws Exception {
        // USER can read books
        mockMvc.perform(get("/api/books").with(httpBasic("user", "user123")))
                .andExpect(status().isOk());

        // USER cannot DELETE /api/books/1 or access /api/admin/metrics
        mockMvc.perform(delete("/api/books/1").with(httpBasic("user", "user123")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/metrics").with(httpBasic("user", "user123")))
                .andExpect(status().isForbidden());

        // ADMIN can do both
        mockMvc.perform(delete("/api/books/1").with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/metrics").with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk());
    }

    @Test
    void passwordEncoderIsBcryptAndTamperedJwtIsRejected() throws Exception {
        assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);

        String validJwt = jwtService.generateToken("user", "USER");
        mockMvc.perform(get("/api/books").header("Authorization", "Bearer " + validJwt))
                .andExpect(status().isOk());

        String tampered = validJwt.substring(0, validJwt.length() - 1) + (validJwt.endsWith("A") ? "B" : "A");
        mockMvc.perform(get("/api/books").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }
}
