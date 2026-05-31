package com.aimock.interview.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI definition with a global JWT bearer security scheme so the
 * "Authorize" button in Swagger UI works for protected endpoints.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI apiDefinition() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI-Powered Mock Interview & Candidate Analytics API")
                        .version("v1")
                        .description("""
                                REST API for the AI-Powered Mock Interview platform.
                                Phase 1 covers authentication, RBAC and user management.
                                Use /api/v1/auth/login to obtain a token, then click
                                Authorize and paste the access token.""")
                        .contact(new Contact().name("Platform Team").email("dev@interview.local"))
                        .license(new License().name("MIT")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME,
                        new SecurityScheme()
                                .name(SECURITY_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
