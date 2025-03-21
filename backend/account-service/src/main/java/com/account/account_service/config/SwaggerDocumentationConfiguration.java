package com.account.account_service.config;

import java.util.List;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class SwaggerDocumentationConfiguration {

	@Bean
	public OpenAPI accountServiceOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("Account Service API")
						.description("API for account service operations")
						.version("1.0.0")
						.contact(new Contact()
								.name("LocLe")
								.url("https://github.com/loc-phuoc")
								.email("loc.le02032003@hcmut.edu.vn")))
				.servers(List.of(new Server()
						.url("http://localhost:8080")
						.description("API Gateway server")))
				.components(new Components()
						.addSecuritySchemes("bearer-jwt", new SecurityScheme()
								.type(SecurityScheme.Type.HTTP)
								.scheme("bearer")
								.bearerFormat("JWT")))
				.addSecurityItem(new SecurityRequirement().addList("bearer-jwt"));
	}

	// @Override
	// public void addResourceHandlers(ResourceHandlerRegistry registry) {
	// registry.addResourceHandler("/swagger-ui/**")
	// .addResourceLocations("classpath:/META-INF/resources/webjars/swagger-ui/4.15.5/");

	// registry.addResourceHandler("/custom-swagger-ui.js")
	// .addResourceLocations("classpath:/static/");
	// }

	// @Bean
	// public GroupedOpenApi publicApi() {
	// return GroupedOpenApi.builder()
	// .group("public-api")
	// .pathsToMatch("/api/v1/**")
	// .build();
	// }

	// @Bean
	// public OpenApiCustomizer customizer() {
	// return openApi -> openApi.addExtension("x-custom-script",
	// "/custom-swagger-ui.js");
	// }
}