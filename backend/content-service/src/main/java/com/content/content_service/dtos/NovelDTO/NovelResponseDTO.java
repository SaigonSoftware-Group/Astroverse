<<<<<<< HEAD
package com.content.content_service.dtos.NovelDTO;

import java.util.Date;

import org.springframework.http.ResponseEntity;

import com.content.content_service.models.NovelEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NovelResponseDTO extends NovelBaseDTO {
    private String id;
    private String authorId;
    private String slug;
    private int ratingAverage;
    private int totalRating;
    private int totalLikes;
    private int totalViews;
    private int totalComments;
    private int totalUpvotes;
    private Date created;
    private Date updated;
}
=======
package com.content.content_service.dtos.NovelDTO;

import java.util.Date;

import lombok.AllArgsConstructor;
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
    private String authorId;
    private String slug;
    private int ratingAverage;
    private int totalRating;
    private int totalLikes;
    private int totalViews;
    private int totalComments;
    private int totalUpvotes;
    private Date created;
    private Date updated;
}
>>>>>>> feat/be/VERSE-4
