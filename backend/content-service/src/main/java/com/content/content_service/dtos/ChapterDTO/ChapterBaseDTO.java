package com.content.content_service.dtos.ChapterDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChapterBaseDTO {
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;
    
    private String altTitle;
    
    @Size(max = 100000, message = "Content must be less than 100,000 characters")
    private String content;
    
    private Integer chapterNumber;
    private Integer wordCount;
    private String status; // DRAFT, PENDING, PUBLISHED, etc.
    private Boolean isPremium;
}