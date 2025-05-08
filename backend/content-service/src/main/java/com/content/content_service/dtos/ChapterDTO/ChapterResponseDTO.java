package com.content.content_service.dtos.ChapterDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChapterResponseDTO {
    private String id;
    private String chapterId;
    private String novelId;
    @Builder.Default
    private String novelTitle = "";
    @Builder.Default
    private String authorName = "";
    private String title;
    private String altTitle;
    private String content;
    private int chapterNumber;
    private int wordCount;
    private String status;
    private boolean approved;
    private int viewCount;
    private boolean isPremium;
    private Date created;
    private Date updated;
}