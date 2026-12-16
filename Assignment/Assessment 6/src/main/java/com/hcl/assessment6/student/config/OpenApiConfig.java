package com.hcl.assessment6.student.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentManagementOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Record Management REST API")
                        .version("v1.0.0")
                        .description("Spring Boot REST service for managing student records with layered architecture, Bean Validation, centralized @ControllerAdvice exception handling, and OpenAPI documentation.")
                        .contact(new Contact()
                                .name("NAVINKUMARPR")
                                .email("navinkumarpr1984@gmail.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development Server")
                ));
    }
}
