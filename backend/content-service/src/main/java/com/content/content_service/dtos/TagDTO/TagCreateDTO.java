package com.content.content_service.dtos.TagDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class TagCreateDTO extends TagBaseDTO {
    @NotBlank(message = "Tag name is required")
    @Size(max = 50, message = "Tag name must be less than 50 characters")
    private String name;
    
    @Builder(builderMethodName = "createDTOBuilder")
    public TagCreateDTO(String name, String description, Boolean isActive) {
        super(name, description, isActive);
    }
}