package com.content.content_service.mappers;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Component;

import com.content.content_service.dtos.CommentDTO.CommentBaseDTO;
import com.content.content_service.dtos.CommentDTO.CommentCreateDTO;
import com.content.content_service.dtos.CommentDTO.CommentResponseDTO;
import com.content.content_service.models.CommentEntity;

@Component
public class CommentMapper {

    /**
     * Convert a CommentCreateDTO to a CommentEntity
     */
    public CommentEntity toEntity(CommentCreateDTO dto) {
        CommentEntity entity = CommentEntity.builder()
                .content(dto.getContent())
                .authorId(new ObjectId(dto.getAuthorId()))
                .targetId(new ObjectId(dto.getTargetId()))
                .targetType(dto.getTargetType())
                .status(dto.getStatus() != null ? dto.getStatus() : "ACTIVE")
                .isEdited(false)
                .likesCount(0)
                .build();
        
        // Only set parentCommentId if it exists
        if (dto.getParentCommentId() != null && !dto.getParentCommentId().trim().isEmpty()) {
            entity.setParentCommentId(new ObjectId(dto.getParentCommentId()));
        }
        
        return entity;
    }
    
    /**
     * Update an existing CommentEntity with data from a CommentBaseDTO
     */
    public void updateEntityFromDTO(CommentBaseDTO dto, CommentEntity entity) {
        // Only update fields that are present in the DTO (not null)
        if (dto.getContent() != null) {
            entity.setContent(dto.getContent());
            entity.setEdited(true);
        }
        
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
    }
    
    /**
     * Convert a CommentEntity to a CommentResponseDTO
     */
    public CommentResponseDTO toResponseDTO(CommentEntity entity) {
        CommentResponseDTO.CommentResponseDTOBuilder builder = CommentResponseDTO.builder()
                .id(entity.getId().toString())
                .content(entity.getContent())
                .authorId(entity.getAuthorId().toString())
                .targetId(entity.getTargetId().toString())
                .targetType(entity.getTargetType())
                .likesCount(entity.getLikesCount())
                .isEdited(entity.isEdited())
                .status(entity.getStatus())
                .created(entity.getCreated())
                .updated(entity.getUpdated());
        
        // Only include parentCommentId if it exists
        if (entity.getParentCommentId() != null) {
            builder.parentCommentId(entity.getParentCommentId().toString());
        }
        
        return builder.build();
    }
}