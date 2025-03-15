package com.content.content_service.models;

import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "comment")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentEntity {
  @Id
  private ObjectId id;
  private String content;
  private ObjectId authorId;

  // What this comment belongs to (story or chapter)
  private ObjectId targetId;
  private String targetType; // "STORY" or "CHAPTER"

  // For nested comments/replies
  private ObjectId parentCommentId;

  private int likesCount;
  private boolean isEdited;
  private String status; // ACTIVE, DELETED, FLAGGED, etc.

  private Date created;
  private Date updated;
}
