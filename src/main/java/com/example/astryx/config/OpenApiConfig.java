package com.example.astryx.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI astryxOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Astryx API")
                .description("REST API для конфігуратора ПК Astryx — керування компонентами, збірками та замовленнями")
                .version("1.0.0"));
    }
}
