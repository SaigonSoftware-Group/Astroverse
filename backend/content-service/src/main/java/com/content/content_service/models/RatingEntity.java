package com.content.content_service.models;

import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "rating")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatingEntity {
  @Id
  private ObjectId id;
  @Indexed(unique = true)
  private String ratingId;
  private String novelId;
  private String accountId;
  private int rating;

  //Maybe add a comment field for the rating
  private String commentId;

  private String status; // ACTIVE, DELETED, FLAGGED, etc.
  private Date created;
  private Date updated;
}
