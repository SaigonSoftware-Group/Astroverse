package com.content.content_service.dtos.TagDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TagResponseDTO {
    private String id;
    private String tagId;
    private String name;
    private String description;
    private String slug;
    private int usageCount;
    private boolean isActive;
    private Date created;
    private Date updated;
}