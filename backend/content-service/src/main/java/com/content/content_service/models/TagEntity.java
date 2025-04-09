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

@Document(collection = "tag")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TagEntity {
  @Id
  private ObjectId id;
  private String tagId;
  @Indexed(unique = true)
  private String name;

  private String description;
  private String slug;
  private int usageCount;
  private boolean isActive;
  private Date created;
  private Date updated;
}
