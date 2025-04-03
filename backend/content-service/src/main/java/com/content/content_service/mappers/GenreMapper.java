package com.content.content_service.mappers;

import org.springframework.stereotype.Component;

import com.content.content_service.dtos.GenreDTO.GenreBaseDTO;
import com.content.content_service.dtos.GenreDTO.GenreCreateDTO;
import com.content.content_service.dtos.GenreDTO.GenreResponseDTO;
import com.content.content_service.models.GenreEntity;

@Component
public class GenreMapper {

    public GenreEntity toEntity(GenreCreateDTO dto) {
        return GenreEntity.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();
    }

    public void updateEntityFromDTO(GenreBaseDTO dto, GenreEntity entity) {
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

    public GenreResponseDTO toResponseDTO(GenreEntity entity) {
        return GenreResponseDTO.builder()
                .id(entity.getId().toString())
                .genreId(entity.getGenreId())
                .name(entity.getName())
                .description(entity.getDescription())
                .slug(entity.getSlug())
                .isActive(entity.isActive())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }
}