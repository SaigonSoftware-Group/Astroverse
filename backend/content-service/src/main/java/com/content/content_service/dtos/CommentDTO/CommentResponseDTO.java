package com.content.content_service.dtos.CommentDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponseDTO {
    private String id;
    private String commentId;
    private String content;
    private String authorId;
    private String targetId;
    private String targetType;
    private String parentCommentId;
    private int likesCount;
    private boolean isEdited;
    private String status;
    private Date created;
    private Date updated;
}