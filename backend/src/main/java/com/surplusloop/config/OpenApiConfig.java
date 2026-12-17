package com.surplusloop.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger: /swagger-ui.html — "Authorize" ile JWT veya (dev/test) X-Dev-User-Id + X-Dev-Roles girilebilir. */
@Configuration
public class OpenApiConfig {

    public static final String BEARER = "bearerAuth";
    public static final String DEV_USER = "devUserId";
    public static final String DEV_ROLES = "devRoles";

    @Bean
    public OpenAPI surplusLoopOpenApi() {
        return new OpenAPI()
                .info(new Info().title("SurplusLoop API").version("v1")
                        .description("İnşaat fazlası malzeme pazaryeri"))
                .components(new Components()
                        .addSecuritySchemes(BEARER, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"))
                        .addSecuritySchemes(DEV_USER, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER).name("X-Dev-User-Id")
                                .description("Sadece dev/test profili. Örn: 4"))
                        .addSecuritySchemes(DEV_ROLES, new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER).name("X-Dev-Roles")
                                .description("Sadece dev/test profili. Örn: BUYER,SELLER")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER))
                .addSecurityItem(new SecurityRequirement().addList(DEV_USER).addList(DEV_ROLES));
    }
}
