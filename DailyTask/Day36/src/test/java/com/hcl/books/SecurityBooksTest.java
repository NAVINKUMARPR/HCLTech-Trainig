package com.hcl.books;

import com.hcl.books.entity.AppUser;
import com.hcl.books.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityBooksTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void usersAreStoredInDbWithBcryptHash() {
        AppUser user = userRepository.findByUsername("user").orElseThrow();
        assertThat(user.getPassword()).startsWith("$2");
        assertThat(passwordEncoder.matches("user123", user.getPassword())).isTrue();
    }

    @Test
    void publicEndpointAllowsAnonymousAccess() throws Exception {
        mockMvc.perform(get("/api/public/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("public"));
    }

    @Test
    void unauthenticatedRequestReturnsCustom401Json() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.path").value("/api/books"));
    }

    @Test
    void userRoleCanReadButGetsCustom403OnUrlAndMethodRules() throws Exception {
        // Allowed: GET /api/books
        mockMvc.perform(get("/api/books").with(httpBasic("user", "user123")))
                .andExpect(status().isOk());

        // Blocked by URL-based rule: POST /api/books -> 403 JSON
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Test\",\"author\":\"A\",\"isbn\":\"978-0135166307\"}"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));

        // Blocked by @PreAuthorize("hasRole('ADMIN')"): DELETE /api/books/1 -> 403 JSON
        mockMvc.perform(delete("/api/books/1").with(httpBasic("user", "user123")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void adminRoleCanCreateAndDeleteBooks() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Spring Patterns\",\"author\":\"K. Rao\",\"isbn\":\"978-1617294945\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Spring Patterns"));

        mockMvc.perform(delete("/api/books/2").with(httpBasic("admin", "admin123")))
                .andExpect(status().isNoContent());
    }
}
