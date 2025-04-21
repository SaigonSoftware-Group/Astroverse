package com.content.content_service.models;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Size;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "novel")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NovelEntity {
  @Id
  private ObjectId id;
  @Size(min = 8, max = 8)
  private String novelId;
  // Core Identity
  private String title;
  private String altTitle;
  private String slug;
  private ObjectId authorId;
  private List<String> genreList;
  private List<String> tagList;
  // Content Detail
  private String description;
  private String source;
  @Builder.Default
  private int wordCount = 0;
  @Builder.Default
  private int chapterCount = 0;
  @Builder.Default
  private int chapterPrice = 0;

  @Builder.Default
  private List<String> chapterList = new ArrayList<>();

  private float ratingAverage;
  private int totalRating;
  private int totalLikes;
  private int totalViews;
  private int totalComments;
  private int totalUpvotes;
  private int totalFollow;

  // For tracking views
  @Builder.Default
  private int viewsToday = 0;
  @Builder.Default
  private int viewsThisWeek = 0;
  @Builder.Default
  private int viewsThisMonth = 0;
  @Builder.Default
  private int viewsThisYear = 0;
  private Date lastViewCountReset;

  // Metadata
  private Date publicationDate;
  private String language;
  private String status;
  @Builder.Default
  private Boolean approved = false;
  private String targetAudience;
  private String publisher;
  private String coverArt;
  // Timer
  @Builder.Default
  private Date created = new Date();
  @Builder.Default
  private Date updated = new Date();
}
