package com.content.content_service.dtos.NovelDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NovelCreateDTO {
    @NotNull(message = "Author ID is required")
    private String authorId;
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;
    private String altTitle;
    @Size(max = 5000, message = "Description must be less than 5000 characters")
    private String description;
    private String source;
    private List<String> genreList;
    private List<String> tagList;
    private String language;
    private String status;
    private String targetAudience;
    private String publisher;
    private String coverArt;
    private Date publicationDate;
}
