package com.content.content_service.repositories;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query; // Import Query
import org.springframework.data.mongodb.repository.Update; // Import Update


import com.content.content_service.models.CommentEntity;

// Keeping <CommentEntity, String> as per your original code,
// but note the findById(ObjectId id) is also present.
public interface CommentRepository extends MongoRepository<CommentEntity, String> {
    Optional<CommentEntity> findById(ObjectId id); // Find by MongoDB's _id

    Optional<CommentEntity> findByCommentId(String commentId); // Find by your sequence-generated String ID

    Page<CommentEntity> findByTargetIdAndTargetTypeAndParentCommentIdIsNull(
            String targetId, String targetType, Pageable pageable);

    Page<CommentEntity> findByParentCommentId(String commentId, Pageable pageable);

    Page<CommentEntity> findByStatus(String status, Pageable pageable);

    Page<CommentEntity> findByContentContainingIgnoreCase(String query, Pageable pageable);

    List<CommentEntity> findByTargetIdAndTargetTypeOrderByLikesCountDesc(
        String targetId, String targetType, Pageable pageable);

    // New method: Count top-level comments for a target
    long countByTargetIdAndTargetTypeAndParentCommentIdIsNull(String targetId, String targetType);

    // New method: Atomically push a child commentId (String) to the parent's replies list
    // Query finds the parent document where commentId matches the first argument (?0)
    // Update pushes the second argument (?1) into the 'replies' array field
    // This replaces the fetch-modify-save approach in your createComment
    @Query("{ 'commentId' : ?0 }")
    @Update("{ '$push' : { 'replies' : ?1 } }")
    void addReplyToParent(String parentCommentId, String childCommentId);
}