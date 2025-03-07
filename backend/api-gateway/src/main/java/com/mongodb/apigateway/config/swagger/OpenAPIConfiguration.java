package com.mongodb.apigateway.config.swagger;

import java.util.ArrayList;
import java.util.List;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenAPIConfiguration {

    // @Autowired
    // private RouteDefinitionLocator locator;
    
    @Bean
    public OpenAPI gatewayOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Astroverse API Documentation")
                .description("API Documentation for Astroverse Microservices")
                .version("1.0.0"));
    }
    
    // @Bean
    // public List<GroupedOpenApi> apis() {
    //     List<GroupedOpenApi> groups = new ArrayList<>();
    //     List<RouteDefinition> definitions = locator.getRouteDefinitions().collectList().block();
        
    //     definitions.stream().filter(routeDefinition -> routeDefinition.getId().matches(".*-swagger"))
    //         .forEach(routeDefinition -> {
    //             String name = routeDefinition.getId().replaceAll("-swagger", "");
    //             groups.add(GroupedOpenApi.builder()
    //                 .pathsToMatch("/" + name + "/**")
    //                 .group(name)
    //                 .build());
    //         });
    //     return groups;
    // }
}