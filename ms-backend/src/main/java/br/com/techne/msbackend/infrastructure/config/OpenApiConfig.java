package br.com.techne.msbackend.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI msBackendOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("MS Backend API")
                        .description("API REST para gerenciamento de alunos")
                        .version("v1")
                        .contact(new Contact()
                                .name("Techne")
                                .url("https://www.techne.com.br")));
    }
}
