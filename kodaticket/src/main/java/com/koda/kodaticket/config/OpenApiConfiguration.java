package com.koda.kodaticket.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {
    @Bean
    public OpenAPI kodaTicketOpenAPI() {
        final String securityShemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("KodaTicket")
                        .description("Ticket Management KodaTicket Movie")
                        .version("v1"))
                .addSecurityItem(new SecurityRequirement().addList(securityShemeName))
                .components(new Components()
                        .addSecuritySchemes(securityShemeName, new SecurityScheme()
                                .name(securityShemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));

    }
}
