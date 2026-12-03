package com.unla.epicentrogourmet.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springdoc.core.customizers.OpenApiCustomizer;

import java.util.List;

@Configuration
public class OpenApiConfiguration {

    @Bean
    @ConditionalOnProperty(name = "personal.demo.enabled", havingValue = "true")
    OpenApiCustomizer documentarPersonalDemo() {
        return api -> {
            var personal = api.getPaths().get("/api/v1/personal");
            if (personal != null) {
                personal.readOperations().forEach(operation -> {
                    operation.setSecurity(List.of());
                    operation.setDescription(operation.getDescription()
                            + " Demo local activa: seleccionar una unidad existente incluida en PERSONAL_DEMO_UNIT_IDS. "
                            + "Acceso local directo, sin login. Correos de alta @example.test. "
                            + "Swagger envía CSRF automáticamente.");
                });
            }
        };
    }

    @Bean
    OpenAPI epicentroGourmetOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Epicentro Gourmet API")
                        .version("1.0")
                        .description("API REST del Hito 3 - Grupo 13, Orientación a Objetos 2, UNLa"));
    }
}
