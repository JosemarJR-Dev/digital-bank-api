package com.example.digitalbank.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI digitalBankOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Digital Bank API")
                .description("API REST para banco digital simplificado com contas, transferências, movimentações e notificações")
                .version("v1")
                .contact(new Contact().name("Time Backend").email("backend@example.com"))
                .license(new License().name("MIT")));
    }
}
