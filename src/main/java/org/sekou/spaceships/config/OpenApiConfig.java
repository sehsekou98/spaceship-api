package org.sekou.spaceships.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI spaceshipsOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Spaceships API")
                .version("1.0")
                .description("CRUD API for Spaceships from series and movies"));
    }
}


