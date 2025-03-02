package com.content.content_service.services;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.content.content_service.models.CommentEntity;
import com.content.content_service.repositories.CommentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class CommentService {
    private final CommentRepository commentRepository;

    public CommentEntity createComment(CommentEntity comment) {
        comment.setCreated(new Date());
        comment.setUpdated(new Date());
        comment.setLikesCount(0);
        comment.setEdited(false);
        comment.setStatus("ACTIVE");
        return commentRepository.save(comment);
    }

    public CommentEntity getCommentById(ObjectId id) {
        return commentRepository.findById(id);
    }

    public Page<CommentEntity> getCommentsByTarget(ObjectId targetId, String targetType, Pageable pageable) {
        return commentRepository.findByTargetIdAndTargetTypeAndParentCommentIdIsNull(
                targetId, targetType, pageable);
    }

    public Page<CommentEntity> getRepliesForComment(ObjectId commentId, Pageable pageable) {
        return commentRepository.findByParentCommentId(commentId, pageable);
    }

    public CommentEntity updateComment(ObjectId id, String newContent) {
        CommentEntity comment = getCommentById(id);
        comment.setContent(newContent);
        comment.setEdited(true);
        comment.setUpdated(new Date());

        log.info("Updating comment with ID: {}", id);
        return commentRepository.save(comment);
    }

    public void deleteComment(ObjectId id) {
        CommentEntity comment = getCommentById(id);
        comment.setStatus("DELETED");
        comment.setUpdated(new Date());
        commentRepository.save(comment);
    }

    public CommentEntity incrementLikes(ObjectId id) {
        CommentEntity comment = getCommentById(id);
        comment.setLikesCount(comment.getLikesCount() + 1);
        return commentRepository.save(comment);
    }

    public CommentEntity decrementLikes(ObjectId id) {
        CommentEntity comment = getCommentById(id);
        if (comment.getLikesCount() > 0) {
            comment.setLikesCount(comment.getLikesCount() - 1);
        }
        return commentRepository.save(comment);
    }

    public CommentEntity flagComment(ObjectId id, String reason) {
        CommentEntity comment = getCommentById(id);
        comment.setStatus("FLAGGED");
        comment.setUpdated(new Date());
        return commentRepository.save(comment);
    }

    public Page<CommentEntity> getCommentsByStatus(String status, Pageable pageable) {
        return commentRepository.findByStatus(status, pageable);
    }

    public Page<CommentEntity> searchCommentsByContent(String query, Pageable pageable) {
        return commentRepository.findByContentContainingIgnoreCase(query, pageable);
    }

    public List<CommentEntity> getPopularComments(ObjectId targetId, String targetType, int limit) {
        return commentRepository.findByTargetIdAndTargetTypeOrderByLikesCountDesc(
                targetId, targetType, Pageable.ofSize(limit));
    }

}
