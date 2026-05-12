package com.todayholding.sirh.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration de Swagger/OpenAPI pour la documentation de l'API.
 */
@Configuration
public class SwaggerConfig {

    @Value("${app.version:1.0.0}")
    private String appVersion;

    @Value("${app.description:Système Intégré de Ressources Humaines (SIRH) de Today Holding}")
    private String appDescription;

    @Value("${app.contact.name:Today Holding}")
    private String contactName;

    @Value("${app.contact.email:contact@todayholding.com}")
    private String contactEmail;

    @Value("${app.contact.url:https://www.todayholding.com}")
    private String contactUrl;

    @Value("${app.license:Propriétaire}")
    private String license;

    @Value("${app.license.url:https://www.todayholding.com/license}")
    private String licenseUrl;

    /**
     * Configuration de l'API OpenAPI.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SIRH API")
                        .version(appVersion)
                        .description(appDescription)
                        .contact(new Contact()
                                .name(contactName)
                                .email(contactEmail)
                                .url(contactUrl)
                        )
                        .license(new License()
                                .name(license)
                                .url(licenseUrl)
                        )
                )
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                        )
                );
    }

    /**
     * Configuration des groupes d'API pour une meilleure organisation.
     */
    @Bean
    public List<GroupedOpenApi> groupedOpenApis() {
        return List.of(
                GroupedOpenApi.builder()
                        .group("Authentification")
                        .pathsToMatch("/api/auth/**", "/api/2fa/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Utilisateurs et Rôles")
                        .pathsToMatch("/api/users/**", "/api/roles/**", "/api/permissions/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Employés")
                        .pathsToMatch("/api/employees/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Départements")
                        .pathsToMatch("/api/departments/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Contrats")
                        .pathsToMatch("/api/contracts/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Congés")
                        .pathsToMatch("/api/leaves/**", "/api/leave-policies/**", "/api/leave-balances/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Pointages")
                        .pathsToMatch("/api/time-entries/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Paie")
                        .pathsToMatch("/api/payrolls/**", "/api/payroll-taxes/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Documents")
                        .pathsToMatch("/api/documents/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Notifications")
                        .pathsToMatch("/api/notifications/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Paramètres")
                        .pathsToMatch("/api/settings/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Workflows")
                        .pathsToMatch("/api/workflows/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Rapports")
                        .pathsToMatch("/api/reports/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Audit")
                        .pathsToMatch("/api/audit-logs/**")
                        .build(),
                GroupedOpenApi.builder()
                        .group("Intégrations")
                        .pathsToMatch("/api/integrations/**")
                        .build()
        );
    }
}