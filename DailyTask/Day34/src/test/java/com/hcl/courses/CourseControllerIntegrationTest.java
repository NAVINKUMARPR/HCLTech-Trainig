package com.hcl.courses;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CourseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void paginatedGetReturnsSeededCourses() throws Exception {
        mockMvc.perform(get("/api/courses?page=0&size=2&sort=courseCode,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].courseCode").value("CS-101"));
    }

    @Test
    void createReturns201WithLocationAndDuplicateReturns409() throws Exception {
        String validJson = """
                {
                  "courseCode": "CS-305",
                  "title": "Microservices Design",
                  "instructor": "M. Verma",
                  "credits": 4,
                  "fee": 299.00,
                  "active": true
                }
                """;

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/courses/")))
                .andExpect(jsonPath("$.courseCode").value("CS-305"));

        // Duplicate courseCode -> 409 Conflict ProblemDetail
        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Course Code"));
    }

    @Test
    void invalidPayloadReturns400ProblemDetailWithFieldErrors() throws Exception {
        String invalidJson = """
                {
                  "courseCode": "bad",
                  "title": "Hi",
                  "instructor": "",
                  "credits": 0,
                  "fee": -10
                }
                """;

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(5)));
    }

    @Test
    void patchAndDeleteFollowRestSemantics() throws Exception {
        // PATCH partial update
        mockMvc.perform(patch("/api/courses/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.courseCode").value("CS-101"));

        // DELETE existing -> 204 No Content
        mockMvc.perform(delete("/api/courses/2"))
                .andExpect(status().isNoContent());

        // GET deleted -> 404 Not Found ProblemDetail
        mockMvc.perform(get("/api/courses/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Course Not Found"));
    }
}
