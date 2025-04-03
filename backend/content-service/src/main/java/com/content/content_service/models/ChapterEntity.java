package com.content.content_service.models;

import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "chapter")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChapterEntity {
  @Id
  private ObjectId id;
  @Size(min = 8, max = 8)
  private String chapterId;
  private ObjectId novelId;

  private String title;
  private String altTitle;
  private String content;

  private int chapterNumber;
  private int wordCount;
  private String status; 
  private int viewCount;
  private boolean isPremium;

  private Date created;
  private Date updated;
}
