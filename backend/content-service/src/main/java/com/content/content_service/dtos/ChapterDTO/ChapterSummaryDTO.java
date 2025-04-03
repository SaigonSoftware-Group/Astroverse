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
public class ChapterSummaryDTO {
    private String id;
    private String novelId;
    private String title;
    private String altTitle;
    private int chapterNumber;
    private int wordCount;
    private String status;
    private int viewCount;
    private boolean isPremium;
    private Date created;
    private Date updated;
}