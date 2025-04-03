package com.content.content_service.models;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Size;

import java.util.Date;
import java.util.List;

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
  private ObjectId id;
  @Size(min = 8, max = 8)
  private String novelId;
  // Core Identity
  private String title;
  private String altTitle;
  private String slug;
  private ObjectId authorId;
  private List<ObjectId> genreList;
  private List<ObjectId> tagList;
  // Content Detail
  private String description;
  private String source;
  private int wordCount;
  private int chapterCount;
  private List<ObjectId> chapterList;
  private int ratingAverage;
  private int totalRating;
  private int totalLikes;
  private int totalViews;
  private int totalComments;
  private int totalUpvotes;

  // For tracking views
  private int viewsToday;
  private int viewsThisWeek;
  private int viewsThisMonth;
  private int viewsThisYear;
  private Date lastViewCountReset;

  // Metadata
  private Date publicationDate;
  private String language;
  private String status;
  private String targetAudience;
  private String publisher;
  private String coverArt;
  // Timer
  private Date created;
  private Date updated;
}
