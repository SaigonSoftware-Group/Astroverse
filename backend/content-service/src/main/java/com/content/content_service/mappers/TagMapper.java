package com.content.content_service.mappers;

import org.springframework.stereotype.Component;

import com.content.content_service.dtos.TagDTO.TagBaseDTO;
import com.content.content_service.dtos.TagDTO.TagCreateDTO;
import com.content.content_service.dtos.TagDTO.TagResponseDTO;
import com.content.content_service.models.TagEntity;

@Component
public class TagMapper {

    public TagEntity toEntity(TagCreateDTO dto) {
        return TagEntity.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .usageCount(0)
                .build();
    }

    public void updateEntityFromDTO(TagBaseDTO dto, TagEntity entity) {
        if (dto.getName() != null) {
            entity.setName(dto.getName());
        }
        
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        
        if (dto.getIsActive() != null) {
            entity.setActive(dto.getIsActive());
        }
    }

    public TagResponseDTO toResponseDTO(TagEntity entity) {
        return TagResponseDTO.builder()
                .id(entity.getId().toString())
                .name(entity.getName())
                .description(entity.getDescription())
                .slug(entity.getSlug())
                .usageCount(entity.getUsageCount())
                .isActive(entity.isActive())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }
}