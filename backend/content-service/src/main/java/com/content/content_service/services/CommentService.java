package com.content.content_service.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.astro.shared.grpc.AccountInfoResponse;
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
    private final SequenceGeneratorServiceClient sequenceGeneratorService;
    private final ContentToAccountServiceClient contentToAccountServiceClient;

    public CommentResponseDTO createComment(CommentCreateDTO dto) {
        CommentEntity comment = commentMapper.toEntity(dto);
        comment.setCommentId(sequenceGeneratorService.generateSequence("comment"));
        comment.setCreated(new Date());
        comment.setUpdated(new Date());
        comment.setLikesCount(0);
        comment.setEdited(false);
        comment.setStatus("ACTIVE");

        log.info("Creating new comment for target: {}", comment.getTargetId());
        CommentEntity savedComment = commentRepository.save(comment);
        if (dto.getParentCommentId() != null) {
            CommentEntity parentComment = commentRepository.findByCommentId(dto.getParentCommentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent comment", "id", dto.getParentCommentId()));
            parentComment.getReplies().add(savedComment.getCommentId());
            commentRepository.save(parentComment);
        }

        return commentMapper.toResponseDTO(savedComment);
    }

    public CommentResponseDTO getCommentById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }

        CommentEntity comment = commentRepository.findByCommentId(id)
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
                targetId, targetType, pageable);

        return comments.map(commentMapper::toResponseDTO);
    }

    public Page<CommentResponseDTO> getRepliesForComment(String commentId, Pageable pageable) {
        if (commentId == null || commentId.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }

        Page<CommentEntity> replies = commentRepository.findByParentCommentId(
                commentId, pageable);

        return replies.map(commentMapper::toResponseDTO);
    }

    public List<CommentResponseDTO> getCommentsTreeByTarget(String targetId, String targetType) {
        if (targetId == null || targetId.trim().isEmpty()) {
            throw new ValidationException("Target ID cannot be empty");
        }

        if (targetType == null || targetType.trim().isEmpty()) {
            throw new ValidationException("Target type cannot be empty");
        }

        // Get all root comments (comments without parent) for the target
        List<CommentEntity> rootComments = commentRepository.findByTargetIdAndTargetTypeAndParentCommentIdIsNull(
                targetId, targetType, PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "created")))
                .getContent();

        // Convert root comments to DTOs and build the tree
        List<CommentResponseDTO> commentTree = new ArrayList<>();
        for (CommentEntity rootComment : rootComments) {
            CommentResponseDTO rootDto = commentMapper.toResponseDTO(rootComment);
            // Recursively fetch and attach all replies
            rootDto.setReplies(fetchRepliesRecursive(rootComment.getCommentId()));
            commentTree.add(enrichComment(rootDto));
        }

        log.info("Retrieved comment tree for target: {} of type: {} with {} root comments",
                targetId, targetType, commentTree.size());

        return commentTree;
    }

    private List<CommentResponseDTO> fetchRepliesRecursive(String commentId) {
        // Get direct replies for the comment
        List<CommentEntity> directReplies = commentRepository.findByParentCommentId(
                commentId, Pageable.unpaged()).getContent();

        // If no replies, return empty list
        if (directReplies.isEmpty()) {
            return new ArrayList<>();
        }

        // Process each reply and recursively fetch its replies
        List<CommentResponseDTO> repliesDto = new ArrayList<>();
        for (CommentEntity reply : directReplies) {
            CommentResponseDTO replyDto = commentMapper.toResponseDTO(reply);
            // Recursive call to get this reply's replies
            replyDto.setReplies(fetchRepliesRecursive(reply.getCommentId()));
            repliesDto.add(replyDto);
        }

        return repliesDto;
    }

    public CommentResponseDTO updateComment(String id, CommentBaseDTO dto) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }

        CommentEntity comment = commentRepository.findByCommentId(id)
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

        CommentEntity comment = commentRepository.findByCommentId(id)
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

        CommentEntity comment = commentRepository.findByCommentId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", id));

        comment.setLikesCount(comment.getLikesCount() + 1);
        CommentEntity updatedComment = commentRepository.save(comment);
        return commentMapper.toResponseDTO(updatedComment);
    }

    public CommentResponseDTO decrementLikes(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Comment ID cannot be empty");
        }

        CommentEntity comment = commentRepository.findByCommentId(id)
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

        CommentEntity comment = commentRepository.findByCommentId(id)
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
                targetId, targetType, Pageable.ofSize(limit));

        return comments.stream()
                .map(commentMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public CommentResponseDTO enrichComment(CommentResponseDTO comment) {
        if (comment == null || comment.getAuthorId() == null) {
            return comment;
        }

        // Get account info for this comment
        List<AccountInfoResponse> accountInfos = contentToAccountServiceClient.getAccountInfos(
                List.of(comment.getAuthorId()));

        if (!accountInfos.isEmpty()) {
            AccountInfoResponse accountInfo = accountInfos.get(0);
            // Enrich the comment with account information
            comment.setAuthorName(accountInfo.getAccountAlias());
            comment.setAuthorAvatar(accountInfo.getAccountAvatar());
        }

        // If there are replies, enrich them recursively
        if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
            List<CommentResponseDTO> enrichedReplies = new ArrayList<>();
            for (CommentResponseDTO reply : comment.getReplies()) {
                enrichedReplies.add(enrichComment(reply));
            }
            comment.setReplies(enrichedReplies);
        }

        return comment;
    }
}
