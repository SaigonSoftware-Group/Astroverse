package com.content.content_service.dtos.NovelDTO;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NovelResponseDTO extends NovelBaseDTO {
    private String id;
    private String novelId;

    private String authorId;
    @Builder.Default
    private String authorName = "Unknown";
    private String slug;
    private float ratingAverage;
    private int totalRating;
    private int totalLikes;
    private int totalViews;
    private int totalComments;
    private int totalUpvotes;
    private int totalFollow;

    private Boolean approved;

    private List<String> chapterList;

    private Date created;
    private Date updated;
}
