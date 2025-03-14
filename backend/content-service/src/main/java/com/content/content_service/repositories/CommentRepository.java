<<<<<<< HEAD
package com.content.content_service.repositories;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.CommentEntity;

public interface CommentRepository extends MongoRepository<CommentEntity, String> {
    CommentEntity findById(ObjectId id);

    Page<CommentEntity> findByTargetIdAndTargetTypeAndParentCommentIdIsNull(
            ObjectId targetId, String targetType, Pageable pageable);

    Page<CommentEntity> findByParentCommentId(ObjectId commentId, Pageable pageable);

    Page<CommentEntity> findByStatus(String status, Pageable pageable);

    Page<CommentEntity> findByContentContainingIgnoreCase(String query, Pageable pageable);

    List<CommentEntity> findByTargetIdAndTargetTypeOrderByLikesCountDesc(
            ObjectId targetId, String targetType, Pageable pageable);
=======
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

    Page<CommentEntity> findByTargetIdAndTargetTypeAndParentCommentIdIsNull(
            ObjectId targetId, String targetType, Pageable pageable);

    Page<CommentEntity> findByParentCommentId(ObjectId commentId, Pageable pageable);

    Page<CommentEntity> findByStatus(String status, Pageable pageable);

    Page<CommentEntity> findByContentContainingIgnoreCase(String query, Pageable pageable);

    List<CommentEntity> findByTargetIdAndTargetTypeOrderByLikesCountDesc(
            ObjectId targetId, String targetType, Pageable pageable);
>>>>>>> feat/be/VERSE-4
}