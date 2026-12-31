package com.hcl.assessment6.student.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void seededStudentsCanBeListedAndFiltered() throws Exception {
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$[*].rollNumber", hasItem("CS2026-001")));

        mockMvc.perform(get("/api/v1/students")
                        .param("department", "Computer Science")
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].rollNumber", hasItem("CS2026-001")));

        mockMvc.perform(get("/api/v1/students/roll/CS2026-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Aarav"));
    }

    @Test
    void fullCrudLifecycleWorksEndToEnd() throws Exception {
        String createPayload = """
                {
                  "rollNumber": "IT2026-101",
                  "firstName": "Vikram",
                  "lastName": "Patel",
                  "email": "vikram.patel@university.edu",
                  "department": "Information Technology",
                  "semester": 4,
                  "gpa": 8.65,
                  "dateOfBirth": "2005-04-12",
                  "enrollmentDate": "2024-08-01"
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/students/")))
                .andExpect(jsonPath("$.rollNumber").value("IT2026-101"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long createdId = createdJson.get("id").asLong();

        // PUT full replacement
        String putPayload = """
                {
                  "rollNumber": "IT2026-101",
                  "firstName": "Vikram",
                  "lastName": "Patel",
                  "email": "vikram.patel@university.edu",
                  "department": "Data Engineering",
                  "semester": 5,
                  "gpa": 9.02,
                  "dateOfBirth": "2005-04-12",
                  "enrollmentDate": "2024-08-01",
                  "status": "ACTIVE"
                }
                """;

        mockMvc.perform(put("/api/v1/students/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Data Engineering"))
                .andExpect(jsonPath("$.semester").value(5))
                .andExpect(jsonPath("$.gpa").value(9.02));

        // PATCH partial update
        String patchPayload = """
                {
                  "gpa": 9.28,
                  "status": "GRADUATED"
                }
                """;

        mockMvc.perform(patch("/api/v1/students/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gpa").value(9.28))
                .andExpect(jsonPath("$.status").value("GRADUATED"))
                .andExpect(jsonPath("$.department").value("Data Engineering"));

        // DELETE and verify 404 afterwards
        mockMvc.perform(delete("/api/v1/students/{id}", createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/students/{id}", createdId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message", containsString(String.valueOf(createdId))));
    }

    @Test
    void beanValidationReturnsStructuredFieldErrors() throws Exception {
        String invalidPayload = """
                {
                  "rollNumber": "bad",
                  "firstName": "A",
                  "lastName": "",
                  "email": "not-an-email",
                  "department": "",
                  "semester": 12,
                  "gpa": 11.5,
                  "dateOfBirth": "2035-01-01",
                  "enrollmentDate": "2035-01-01"
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.fieldErrors.rollNumber").exists())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.semester").exists())
                .andExpect(jsonPath("$.fieldErrors.gpa").exists());
    }

    @Test
    void controllerAdviceHandlesConflictsEmptyPatchAndMalformedRequests() throws Exception {
        // Duplicate roll number against seeded CS2026-001
        String duplicateRoll = """
                {
                  "rollNumber": "CS2026-001",
                  "firstName": "Test",
                  "lastName": "User",
                  "email": "unique.test@university.edu",
                  "department": "Computer Science",
                  "semester": 2,
                  "gpa": 7.5,
                  "dateOfBirth": "2005-06-15",
                  "enrollmentDate": "2024-08-01"
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateRoll))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // Empty PATCH body
        mockMvc.perform(patch("/api/v1/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Invalid path variable type
        mockMvc.perform(get("/api/v1/students/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Malformed JSON
        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalidJson"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void openApiDocsEndpointIsExposed() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.info.title").value("Student Record Management REST API"))
                .andExpect(jsonPath("$.paths['/api/v1/students']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/students/{id}']").exists());
    }
}
