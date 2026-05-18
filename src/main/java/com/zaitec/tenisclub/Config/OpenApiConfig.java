package com.zaitec.tenisclub.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {// Configuración de OpenAPI para la documentación de la API. Esta clase define un bean de OpenAPI que configura un esquema de seguridad para JWT, lo que permite que Swagger UI reconozca y utilice el token JWT para autenticar las solicitudes a los endpoints protegidos y así poder probarlos directamente desde la interfaz de Swagger UI. Esto es especialmente útil para desarrolladores que quieran interactuar con la API de manera fácil y rápida durante el desarrollo y las pruebas.

    

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                )
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
