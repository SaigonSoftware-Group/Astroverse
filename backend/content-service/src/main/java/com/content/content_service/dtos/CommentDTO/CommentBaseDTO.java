package com.content.content_service.dtos.CommentDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentBaseDTO {
    @Size(max = 2000, message = "Content must be less than 2000 characters")
    private String content;
    
    private String status; // ACTIVE, DELETED, FLAGGED, etc.
}