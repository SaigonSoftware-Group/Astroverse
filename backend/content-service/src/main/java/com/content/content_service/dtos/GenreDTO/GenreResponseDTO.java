package com.content.content_service.dtos.GenreDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenreResponseDTO {
    private String id;
    private String genreId;
    private String name;
    private String description;
    private String slug;
    private boolean isActive;
    private Date created;
    private Date updated;
}