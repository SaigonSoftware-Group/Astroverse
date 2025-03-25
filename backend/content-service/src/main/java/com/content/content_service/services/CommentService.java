package com.content.content_service.services;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.content.content_service.dtos.CommentDTO.CommentBaseDTO;
import com.content.content_service.dtos.CommentDTO.CommentCreateDTO;
import com.content.content_service.dtos.CommentDTO.CommentResponseDTO;
import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.exceptions.ValidationException;
import com.content.content_service.mappers.CommentMapper;
import com.content.content_service.models.CommentEntity;
import com.content.content_service.repositories.CommentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;

    public CommentResponseDTO createComment(CommentCreateDTO dto) {
        CommentEntity comment = commentMapper.toEntity(dto);
        
        comment.setCreated(new Date());
        comment.setUpdated(new Date());
        comment.setLikesCount(0);
        comment.setEdited(false);
        comment.setStatus("ACTIVE");
        
        log.info("Creating new comment for target: {}", comment.getTargetId());
        CommentEntity savedComment = commentRepository.save(comment);
        return commentMapper.toResponseDTO(savedComment);
    }

    public CommentResponseDTO getCommentById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }
        
        CommentEntity comment = commentRepository.findById(new ObjectId(id))
            .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        
        return commentMapper.toResponseDTO(comment);
    }

    public Page<CommentResponseDTO> getCommentsByTarget(String targetId, String targetType, Pageable pageable) {
        if (targetId == null || targetId.trim().isEmpty()) {
            throw new ValidationException("Target ID cannot be empty");
        }
        
        if (targetType == null || targetType.trim().isEmpty()) {
            throw new ValidationException("Target type cannot be empty");
        }
        
        Page<CommentEntity> comments = commentRepository.findByTargetIdAndTargetTypeAndParentCommentIdIsNull(
                new ObjectId(targetId), targetType, pageable);
                
        return comments.map(commentMapper::toResponseDTO);
    }

    public Page<CommentResponseDTO> getRepliesForComment(String commentId, Pageable pageable) {
        if (commentId == null || commentId.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }
        
        Page<CommentEntity> replies = commentRepository.findByParentCommentId(
                new ObjectId(commentId), pageable);
                
        return replies.map(commentMapper::toResponseDTO);
    }

    public CommentResponseDTO updateComment(String id, CommentBaseDTO dto) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }
        
        CommentEntity comment = commentRepository.findById(new ObjectId(id))
            .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
        
        commentMapper.updateEntityFromDTO(dto, comment);
        comment.setEdited(true);
        comment.setUpdated(new Date());

        log.info("Updating comment with ID: {}", id);
        CommentEntity updatedComment = commentRepository.save(comment);
        return commentMapper.toResponseDTO(updatedComment);
    }

    public void deleteComment(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }
        
        CommentEntity comment = commentRepository.findById(new ObjectId(id))
            .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
            
        comment.setStatus("DELETED");
        comment.setUpdated(new Date());
        commentRepository.save(comment);
        
        log.info("Deleted (marked as DELETED) comment with ID: {}", id);
    }

    public CommentResponseDTO incrementLikes(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }
        
        CommentEntity comment = commentRepository.findById(new ObjectId(id))
            .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
            
        comment.setLikesCount(comment.getLikesCount() + 1);
        CommentEntity updatedComment = commentRepository.save(comment);
        return commentMapper.toResponseDTO(updatedComment);
    }

    public CommentResponseDTO decrementLikes(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }
        
        CommentEntity comment = commentRepository.findById(new ObjectId(id))
            .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
            
        if (comment.getLikesCount() > 0) {
            comment.setLikesCount(comment.getLikesCount() - 1);
        }
        
        CommentEntity updatedComment = commentRepository.save(comment);
        return commentMapper.toResponseDTO(updatedComment);
    }

    public CommentResponseDTO flagComment(String id, String reason) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }
        
        CommentEntity comment = commentRepository.findById(new ObjectId(id))
            .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));
            
        comment.setStatus("FLAGGED");
        comment.setUpdated(new Date());
        
        CommentEntity updatedComment = commentRepository.save(comment);
        return commentMapper.toResponseDTO(updatedComment);
    }

    public Page<CommentResponseDTO> getCommentsByStatus(String status, Pageable pageable) {
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Status cannot be empty");
        }
        
        Page<CommentEntity> comments = commentRepository.findByStatus(status, pageable);
        return comments.map(commentMapper::toResponseDTO);
    }

    public Page<CommentResponseDTO> searchCommentsByContent(String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            throw new ValidationException("Search query cannot be empty");
        }
        
        Page<CommentEntity> comments = commentRepository.findByContentContainingIgnoreCase(query, pageable);
        return comments.map(commentMapper::toResponseDTO);
    }

    public List<CommentResponseDTO> getPopularComments(String targetId, String targetType, int limit) {
        if (targetId == null || targetId.trim().isEmpty()) {
            throw new ValidationException("Target ID cannot be empty");
        }
        
        if (targetType == null || targetType.trim().isEmpty()) {
            throw new ValidationException("Target type cannot be empty");
        }
        
        if (limit <= 0) {
            throw new ValidationException("Limit must be greater than zero");
        }
        
        List<CommentEntity> comments = commentRepository.findByTargetIdAndTargetTypeOrderByLikesCountDesc(
                new ObjectId(targetId), targetType, Pageable.ofSize(limit));
                
        return comments.stream()
            .map(commentMapper::toResponseDTO)
            .collect(Collectors.toList());
    }
}
