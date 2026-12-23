package com.nexcart.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info= @Info(
                title = "NexCart API Documentation",
                version = "1.0",
                description = "API documentation for the NexCart application",
                contact = @Contact(
                        name = "Saurav Pandey",
                        email = "sauravpandey177@gmail.com"
                )
        ),
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }

)

@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")


public class APIDocConfig {

}
