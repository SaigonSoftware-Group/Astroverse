package com.content.content_service.models;

import java.util.Date;
import java.util.List;
import java.util.ArrayList; // Import ArrayList
import java.util.HashSet; // Import HashSet
import java.util.Set; // Import Set

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient; // Import Transient for fields not stored

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder.Default; // Import Default for builder initialization

@Document(collection = "comment")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentEntity {
    @Id
    private ObjectId id;

    private String commentId;
    private String content;
    private String authorId;
    private String targetId;
    private String targetType; // "STORY" or "CHAPTER"
    private String parentCommentId;

    @Default
    private List<String> replies = new ArrayList<>();

    private int likesCount; // Still useful for quick display

    // New field: Stores authorIds of users who liked the comment
    // Using Set to implicitly handle uniqueness, though DB $addToSet will ensure it
    @Default
    private Set<String> likedBy = new HashSet<>(); // Initialize directly

    private boolean isEdited;
    private String status; // ACTIVE, DELETED, FLAGGED, etc.

    private Date created;
    private Date updated;

    @Transient
    private List<CommentEntity> descendants;
}