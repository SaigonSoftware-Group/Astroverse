package com.content.content_service.dtos.ChapterDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ChapterCreateDTO extends ChapterBaseDTO {
    @NotBlank(message = "Novel ID is required")
    private String novelId;
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;
    
    @NotBlank(message = "Content is required")
    private String content;
    
    @NotNull(message = "Chapter number is required")
    private Integer chapterNumber;

    private String status; // DRAFT, PENDING, PUBLISHED, etc.
}