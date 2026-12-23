package com.hcl.books.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Books API",
                version = "1.0.0",
                description = "In-memory Books REST API with Bean Validation, custom @ValidIsbn checks, and RFC 9457 ProblemDetail error responses.",
                contact = @Contact(name = "Library API Team", email = "library-api@example.com"),
                license = @License(name = "MIT", url = "https://opensource.org/licenses/MIT")),
        servers = {
                @Server(url = "http://127.0.0.1:8080", description = "Local development server")
        })
public class OpenApiConfig {

    @Bean
    public OpenAPI booksOpenApi() {
        // Empty SecurityRequirement explicitly documents public endpoints for OpenAPI linters.
        return new OpenAPI().addSecurityItem(new SecurityRequirement());
    }
}
