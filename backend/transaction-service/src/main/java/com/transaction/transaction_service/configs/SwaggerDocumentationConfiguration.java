
package com.transaction.transaction_service.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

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
								.email("duy.nguyeneagle38@hcmut.edu.vn")));
	}
}
