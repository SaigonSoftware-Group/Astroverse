package com.content.content_service.repositories;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.CommentEntity;

public interface CommentRepository extends MongoRepository<CommentEntity, String> {
    Optional<CommentEntity> findById(ObjectId id);

    Optional<CommentEntity> findByCommentId(String commentId);

    Page<CommentEntity> findByTargetIdAndTargetTypeAndParentCommentIdIsNull(
            String targetId, String targetType, Pageable pageable);

    Page<CommentEntity> findByParentCommentId(String commentId, Pageable pageable);

    Page<CommentEntity> findByStatus(String status, Pageable pageable);

    Page<CommentEntity> findByContentContainingIgnoreCase(String query, Pageable pageable);

    List<CommentEntity> findByTargetIdAndTargetTypeOrderByLikesCountDesc(
        String targetId, String targetType, Pageable pageable);
}