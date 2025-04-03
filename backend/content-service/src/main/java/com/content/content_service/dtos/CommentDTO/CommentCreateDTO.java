package com.content.content_service.dtos.CommentDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class CommentCreateDTO extends CommentBaseDTO {
    @NotBlank(message = "Content is required")
    private String content;
    
    @NotBlank(message = "Author ID is required")
    private String authorId;
    
    @NotBlank(message = "Target ID is required")
    private String targetId;
    
    @NotBlank(message = "Target type is required")
    private String targetType; // "STORY" or "CHAPTER"
    
    // Optional for replies
    private String parentCommentId;
    
    @Builder(builderMethodName = "createDTOBuilder")
    public CommentCreateDTO(String content, String status, String authorId, String targetId, String targetType, String parentCommentId) {
        super(content, status);
        this.authorId = authorId;
        this.targetId = targetId;
        this.targetType = targetType;
        this.parentCommentId = parentCommentId;
    }
}