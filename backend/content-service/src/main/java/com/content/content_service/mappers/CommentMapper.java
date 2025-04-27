package com.content.content_service.mappers;

import org.springframework.stereotype.Component;

import com.content.content_service.dtos.CommentDTO.CommentBaseDTO;
import com.content.content_service.dtos.CommentDTO.CommentCreateDTO;
import com.content.content_service.dtos.CommentDTO.CommentResponseDTO;
import com.content.content_service.models.CommentEntity;

import java.util.ArrayList; // Import ArrayList
import java.util.HashSet; // Import HashSet
import java.util.List; // Import List

@Component // Assumes manual implementation or MapStruct with Spring component model
public class CommentMapper {

    // toEntity remains the same
    public CommentEntity toEntity(CommentCreateDTO dto) {
        CommentEntity entity = CommentEntity.builder()
                .content(dto.getContent())
                .authorId(dto.getAuthorId())
                .targetId(dto.getTargetId())
                .targetType(dto.getTargetType())
                // status, isEdited, likesCount, created, updated, id, commentId will be set in service
                // replies and likedBy lists are initialized by default
                .build();

        if (dto.getParentCommentId() != null && !dto.getParentCommentId().trim().isEmpty()) {
            entity.setParentCommentId(dto.getParentCommentId());
        }

        return entity;
    }

    // updateEntityFromDTO remains the same
    public void updateEntityFromDTO(CommentBaseDTO dto, CommentEntity entity) {
        if (dto.getContent() != null) {
            entity.setContent(dto.getContent());
            // Edited status set in service
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
    }

    public CommentResponseDTO toResponseDTO(CommentEntity entity) {
        if (entity == null) {
            return null;
        }

        CommentResponseDTO.CommentResponseDTOBuilder builder = CommentResponseDTO.builder()
                .id(entity.getId() != null ? entity.getId().toString() : null)
                .commentId(entity.getCommentId())
                .content(entity.getContent())
                .authorId(entity.getAuthorId())
                .targetId(entity.getTargetId())
                .targetType(entity.getTargetType())
                .likesCount(entity.getLikesCount())
                .likedBy(entity.getLikedBy() != null ? new HashSet<>(entity.getLikedBy()) : new HashSet<>()) // Map likedBy
                .isEdited(entity.isEdited())
                .status(entity.getStatus())
                .created(entity.getCreated())
                .updated(entity.getUpdated());

        if (entity.getParentCommentId() != null && !entity.getParentCommentId().trim().isEmpty()) {
            builder.parentCommentId(entity.getParentCommentId());
        }

        // Note: replies list is still populated manually in the service tree building
        // Initialize here to avoid null pointer if not set later
        builder.replies(new ArrayList<>());


        return builder.build();
    }

    public List<CommentResponseDTO> toResponseDTOList(List<CommentEntity> entities) {
        if (entities == null) {
            return null;
        }
        List<CommentResponseDTO> list = new ArrayList<>(entities.size());
        for (CommentEntity entity : entities) {
            list.add(toResponseDTO(entity));
        }
        return list;
    }
}