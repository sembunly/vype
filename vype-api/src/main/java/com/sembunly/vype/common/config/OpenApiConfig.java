package com.sembunly.vype.common.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.components.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.*;

import java.util.List;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI vypeOpenApi() {
        String scheme = "bearerAuth";
        return new OpenAPI()
                .info(new Info().title("VYPE API").version("v1")
                        .description("Authentication and social media API"))
                .servers(List.of(new Server().url("/").description("Current server")))
                .components(new Components().addSecuritySchemes(scheme,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(scheme));
    }
}
