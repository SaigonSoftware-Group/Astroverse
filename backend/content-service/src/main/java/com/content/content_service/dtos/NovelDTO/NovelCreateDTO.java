package com.content.content_service.dtos.NovelDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NovelCreateDTO extends NovelBaseDTO {
    @NotNull(message = "Author ID is required")
    private String authorId;
}
