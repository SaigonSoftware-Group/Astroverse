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

@Document(collection = "genre")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenreEntity {
  @Id
  private ObjectId id;
  private String genreId;
  @Indexed(unique = true)
  private String name;
  private String description;
  private String slug; // URL-friendly version of a name or title e.g: /genres/science-fiction
  private boolean isActive;
  private Date created;
  private Date updated;
}
