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

public interface CommentRepository extends MongoRepository<CommentEntity, String> {
    Optional<CommentEntity> findById(ObjectId id);
    Optional<CommentEntity> findByCommentId(String commentId);
    Page<CommentEntity> findByTargetIdAndTargetTypeAndParentCommentIdIsNull(String targetId, String targetType, Pageable pageable);
    Page<CommentEntity> findByParentCommentId(String commentId, Pageable pageable);
    Page<CommentEntity> findByStatus(String status, Pageable pageable);
    Page<CommentEntity> findByContentContainingIgnoreCase(String query, Pageable pageable);
    List<CommentEntity> findByTargetIdAndTargetTypeOrderByLikesCountDesc(String targetId, String targetType, Pageable pageable);
    long countByTargetIdAndTargetTypeAndParentCommentIdIsNull(String targetId, String targetType);

    @Query("{ 'commentId' : ?0 }")
    @Update("{ '$push' : { 'replies' : ?1 } }")
    void addReplyToParent(String parentCommentId, String childCommentId); // Keep this if used

    // --- New Like/Unlike Methods ---

    /**
     * Atomically adds a userId to the likedBy set and increments likesCount
     * only if the userId is not already present in the set.
     * @param commentId The comment's unique string ID.
     * @param userId The ID of the user liking the comment.
     * @return The number of documents modified (should be 1 if successful, 0 if user already liked or comment not found).
     */
    @Query("{ 'commentId' : ?0 }")
    @Update("{ '$addToSet': { 'likedBy': ?1 }, '$inc': { 'likesCount': 1 } }")
    long addUserToLikes(String commentId, String userId);

    /**
     * Atomically removes a userId from the likedBy set and decrements likesCount
     * only if the userId is present in the set.
     * @param commentId The comment's unique string ID.
     * @param userId The ID of the user unliking the comment.
     * @return The number of documents modified (should be 1 if successful, 0 if user hadn't liked or comment not found).
     */
    @Query("{ 'commentId' : ?0 }")
    @Update("{ '$pull': { 'likedBy': ?1 }, '$inc': { 'likesCount': -1 } }")
    long removeUserFromLikes(String commentId, String userId);

}