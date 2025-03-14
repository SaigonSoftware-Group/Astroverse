<<<<<<< HEAD
package com.content.content_service.models;

import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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
  private ObjectId storyId;

  private String title;
  private String altTitle;
  private String content;

  private int chapterNumber;
  private int wordCount;
  private String status; // DRAFT, PUBLISHED, etc.
  private int viewCount;
  private boolean isPremium;

  private Date created;
  private Date updated;
}
=======
package com.content.content_service.models;

import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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
>>>>>>> feat/be/VERSE-4
