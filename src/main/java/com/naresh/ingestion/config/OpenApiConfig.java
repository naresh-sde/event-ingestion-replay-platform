package com.naresh.ingestion.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ingestionOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Event Ingestion & Replay Platform API")
                .version("v1")
                .description("Ingest events, query them, and replay historical events")
                .contact(new Contact().name("Naresh Nagula")));
    }
}
