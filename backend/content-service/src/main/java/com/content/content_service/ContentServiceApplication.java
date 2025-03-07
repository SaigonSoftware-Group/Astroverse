package com.content.content_service;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(tags = {
        @Tag(name = "Chapter", description = "Chapter management endpoints"),
        @Tag(name = "Novel", description = "Novel management endpoints"),
        @Tag(name = "Tag", description = "Tag management endpoints"),
        @Tag(name = "Genre", description = "Genre management endpoints"),
        @Tag(name = "Comment", description = "Comment management endpoints")
})
public class ContentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ContentServiceApplication.class, args);
    }
}
