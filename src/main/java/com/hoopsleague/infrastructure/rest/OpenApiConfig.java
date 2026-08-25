package com.hoopsleague.infrastructure.rest;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadatos de la documentación OpenAPI que expone Swagger UI. */
@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI hoopsLeagueOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Hoops League API")
                .version("v1")
                .description("API REST para administrar una liga amateur de básquetbol: "
                        + "equipos, rosters, partidos y tabla de posiciones."));
    }
}
