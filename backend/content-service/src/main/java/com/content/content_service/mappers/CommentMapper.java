package com.content.content_service.mappers;

import org.springframework.stereotype.Component;

import com.content.content_service.dtos.CommentDTO.CommentBaseDTO;
import com.content.content_service.dtos.CommentDTO.CommentCreateDTO;
import com.content.content_service.dtos.CommentDTO.CommentResponseDTO;
import com.content.content_service.models.CommentEntity;

import java.util.ArrayList; // Import ArrayList
import java.util.List; // Import List

@Component // Assumes manual implementation or MapStruct with Spring component model
public class CommentMapper {

    /**
     * Convert a CommentCreateDTO to a CommentEntity
     */
    public CommentEntity toEntity(CommentCreateDTO dto) {
        CommentEntity entity = CommentEntity.builder()
                .content(dto.getContent())
                .authorId(dto.getAuthorId())
                .targetId(dto.getTargetId())
                .targetType(dto.getTargetType())
                // status, isEdited, likesCount, created, updated, id, commentId will be set in service
                // replies list is initialized by default
                .build();

        // Only set parentCommentId if it exists
        if (dto.getParentCommentId() != null && !dto.getParentCommentId().trim().isEmpty()) {
            entity.setParentCommentId(dto.getParentCommentId());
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
            // entity.setEdited(true); // Edited status should be set in service as it implies modification
        }

        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
    }

    /**
     * Convert a CommentEntity to a CommentResponseDTO
     * Note: The 'replies' list in CommentResponseDTO is populated manually in the service
     * when building the tree structure after aggregation.
     */
    public CommentResponseDTO toResponseDTO(CommentEntity entity) {
        CommentResponseDTO.CommentResponseDTOBuilder builder = CommentResponseDTO.builder()
                // Safely convert ObjectId to String
                .id(entity.getId() != null ? entity.getId().toString() : null)
                // Use the sequence-generated String commentId
                .commentId(entity.getCommentId())
                .content(entity.getContent())
                 // Safely convert authorId (assuming String, but adding check)
                .authorId(entity.getAuthorId())
                // Safely convert targetId (assuming String, but adding check)
                .targetId(entity.getTargetId())
                .targetType(entity.getTargetType())
                .likesCount(entity.getLikesCount())
                .isEdited(entity.isEdited())
                .status(entity.getStatus())
                .created(entity.getCreated())
                .updated(entity.getUpdated());

        // Only include parentCommentId if it exists and is not empty
        if (entity.getParentCommentId() != null && !entity.getParentCommentId().trim().isEmpty()) {
             builder.parentCommentId(entity.getParentCommentId()); // Parent ID is already a String
        }

        // The 'replies' list for the DTO is populated separately during tree building in the service

        return builder.build();
    }

    // Helper method to convert a list of entities to a list of DTOs (shallow conversion)
    // This is useful but doesn't build the nested 'replies' structure.
    public List<CommentResponseDTO> toResponseDTOList(List<CommentEntity> entities) {
        if (entities == null) {
            return null;
        }
        List<CommentResponseDTO> list = new ArrayList<>(entities.size());
        for (CommentEntity entity : entities) {
            list.add(toResponseDTO(entity)); // Calls the single entity mapper
        }
        return list;
    }
}