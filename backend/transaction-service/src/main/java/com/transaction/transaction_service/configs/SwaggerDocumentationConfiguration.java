
package com.transaction.transaction_service.configs;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
	public OpenAPI transactionServiceOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("Transaction Service API")
						.description("API for transaction management operations")
						.version("1.0.0")
						.contact(new Contact()
								.name("DuyNguyen")
								.url("https://github.com/duynguyen38")
								.email("duy.nguyeneagle38@hcmut.edu.vn")))
				.servers(List.of(new Server()
						.url("http://localhost:8080")
						.description("API Gateway server")))
				.components(new Components()
						.addSecuritySchemes("accessToken", new SecurityScheme()
								.type(SecurityScheme.Type.HTTP)
								.scheme("bearer")
								.bearerFormat("JWT")
								.description("Access token for API authentication")))
				.addSecurityItem(new SecurityRequirement().addList("accessToken"));
	}
}
