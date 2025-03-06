package com.account.account_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerDocumentationConfiguration {

	@Bean
	public OpenAPI accountServiceOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("Account Service API")
						.description("API for account management operations")
						.version("1.0.0")
						.contact(new Contact()
								.name("LocLe")
								.url("https://github.com/loc-phuoc")
								.email("loc.le02032003@hcmut.edu.vn")));
	}
}