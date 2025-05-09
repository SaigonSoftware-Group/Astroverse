package com.content.content_service.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet; // Import HashSet
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Optional, but good practice for multi-step ops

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

    // --- Helper for Input Validation ---
    private void validateId(String id, String idName) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException(idName + " cannot be empty");
        }
    }

    @Transactional // Good practice for create involving parent update
    public CommentResponseDTO createComment(CommentCreateDTO dto) {
        CommentEntity comment = commentMapper.toEntity(dto);
        comment.setCommentId(sequenceGeneratorService.generateSequence("comment"));
        comment.setCreated(new Date());
        comment.setUpdated(new Date());
        comment.setLikesCount(0);
        comment.setLikedBy(new HashSet<>()); // Ensure initialized
        comment.setEdited(false);
        comment.setStatus("ACTIVE");

        log.info("Creating new comment for target: {}", comment.getTargetId());
        CommentEntity savedComment = commentRepository.save(comment);

        // Update parent's replies list if it's a reply
        if (dto.getParentCommentId() != null && !dto.getParentCommentId().trim().isEmpty()) {
            // Use atomic update for parent instead of fetch-modify-save
            commentRepository.addReplyToParent(dto.getParentCommentId(), savedComment.getCommentId());
            // Note: We might want to check if the parent exists first or handle potential errors
            // from addReplyToParent if the parent ID was invalid, though the atomic nature helps.
            // For simplicity here, we assume parentCommentId is valid if provided.
        }

        // Enrich and return
        return enrichComment(commentMapper.toResponseDTO(savedComment));
    }

    public CommentResponseDTO getCommentById(String commentId) {
        validateId(commentId, "Comment ID");

        CommentEntity comment = commentRepository.findByCommentId(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "commentId", commentId));

        // Enrich and return
        return enrichComment(commentMapper.toResponseDTO(comment));
    }

    public Page<CommentResponseDTO> getCommentsByTarget(String targetId, String targetType, Pageable pageable) {
        validateId(targetId, "Target ID");
        validateId(targetType, "Target type");

        Page<CommentEntity> comments = commentRepository.findByTargetIdAndTargetTypeAndParentCommentIdIsNull(
                targetId, targetType, pageable);

        // Enrich each comment in the page
        return comments.map(commentMapper::toResponseDTO).map(this::enrichComment);
    }

    public Page<CommentResponseDTO> getRepliesForComment(String commentId, Pageable pageable) {
        validateId(commentId, "Comment ID");

        Page<CommentEntity> replies = commentRepository.findByParentCommentId(
                commentId, pageable);

        // Enrich each reply in the page
        return replies.map(commentMapper::toResponseDTO).map(this::enrichComment);
    }

    // --- Like/Unlike Functionality ---

    @Transactional // Still good practice for read-then-conditionally-write
    public CommentResponseDTO likeComment(String commentId, String userId) {
        validateId(commentId, "Comment ID");
        validateId(userId, "User ID");

        // 1. Fetch the comment first to check existence and current liked status
        CommentEntity comment = commentRepository.findByCommentId(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "commentId", commentId));

        // 2. Check if the user has already liked this comment
        if (comment.getLikedBy() != null && comment.getLikedBy().contains(userId)) {
            log.info("User {} already liked comment {}. Returning current state.", userId, commentId);
            // User already liked, return the current state without attempting update
            throw new ValidationException("User has already liked this comment");
        }

        // 3. User has NOT liked it yet, proceed with the atomic update
        log.debug("Attempting to add like for user {} on comment {}", userId, commentId);
        long updatedCount = commentRepository.addUserToLikes(commentId, userId);

        // 4. Handle the update result
        if (updatedCount > 0) {
            // Success! The like was added atomically.
            log.info("User {} successfully liked comment {}", userId, commentId);
            // Fetch the *updated* state to return the latest count and list.
            // This fetch is necessary because the 'comment' object we have is stale.
            CommentEntity updatedComment = commentRepository.findByCommentId(commentId)
                 .orElseThrow(() -> {
                     // This case is highly unlikely if updatedCount was > 0, but handle defensively
                     log.error("Comment {} not found after successful like update for user {}. Potential inconsistency.", commentId, userId);
                     return new ResourceNotFoundException("Comment", "commentId", commentId);
                 });
            return enrichComment(commentMapper.toResponseDTO(updatedComment));
        } else {
            // This case is now more unexpected if the pre-check passed.
            // It might indicate a concurrent modification (e.g., comment deleted between fetch and update)
            // or a very rare race condition where another process added the like *exactly* between
            // our check and our update attempt, *and* the DB resolved that race condition
            // by letting the other process win, resulting in our $addToSet doing nothing.
            log.warn("addUserToLikes returned 0 for comment {} user {}, despite pre-check indicating user had not liked. " +
                     "Possible concurrent modification or race condition. Re-fetching definitive current state.", commentId, userId);
            // Fetch the current state again to be sure what to return.
             CommentEntity currentState = commentRepository.findByCommentId(commentId)
                 .orElseThrow(() -> new ResourceNotFoundException("Comment", "commentId", commentId)); // Or maybe it *was* deleted
            return enrichComment(commentMapper.toResponseDTO(currentState));
        }
    }

    @Transactional // Still good practice for read-then-conditionally-write
    public CommentResponseDTO unlikeComment(String commentId, String userId) {
        validateId(commentId, "Comment ID");
        validateId(userId, "User ID");

        // 1. Fetch the comment first
        CommentEntity comment = commentRepository.findByCommentId(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "commentId", commentId));

        // 2. Check if the user has actually liked this comment
        if (comment.getLikedBy() == null || !comment.getLikedBy().contains(userId)) {
            log.info("User {} had not liked comment {}. Returning current state.", userId, commentId);
            throw new ValidationException("User has not liked this comment");
        }

        // 3. User HAS liked it, proceed with the atomic update
        log.debug("Attempting to remove like for user {} on comment {}", userId, commentId);
        long updatedCount = commentRepository.removeUserFromLikes(commentId, userId);

        // 4. Handle the update result
        if (updatedCount > 0) {
            // Success! The unlike was processed atomically.
            log.info("User {} successfully unliked comment {}", userId, commentId);
            // Fetch the updated state.
            CommentEntity updatedComment = commentRepository.findByCommentId(commentId)
                 .orElseThrow(() -> {
                      log.error("Comment {} not found after successful unlike update for user {}. Potential inconsistency.", commentId, userId);
                      return new ResourceNotFoundException("Comment", "commentId", commentId);
                 });
            return enrichComment(commentMapper.toResponseDTO(updatedComment));
        } else {
            // Similar to the like case, this is unexpected if the pre-check passed.
            // Could indicate concurrent modification or a race condition where another process
            // removed the like just before our update attempt.
             log.warn("removeUserFromLikes returned 0 for comment {} user {}, despite pre-check indicating user had liked. " +
                     "Possible concurrent modification or race condition. Re-fetching definitive current state.", commentId, userId);
            // Fetch the current state again.
             CommentEntity currentState = commentRepository.findByCommentId(commentId)
                  .orElseThrow(() -> new ResourceNotFoundException("Comment", "commentId", commentId));
             return enrichComment(commentMapper.toResponseDTO(currentState));
        }
    }


    // --- Other Methods (Update, Delete, Tree, etc.) ---

    public List<CommentResponseDTO> getCommentsTreeByTarget(String targetId, String targetType) {
        validateId(targetId, "Target ID");
        validateId(targetType, "Target type");

        // Get all root comments (comments without parent) for the target
        List<CommentEntity> rootComments = commentRepository.findByTargetIdAndTargetTypeAndParentCommentIdIsNull(
                targetId, targetType, PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "created")))
                .getContent();

        // Convert root comments to DTOs and build the tree recursively
        List<CommentResponseDTO> commentTree = new ArrayList<>();
        for (CommentEntity rootComment : rootComments) {
            CommentResponseDTO rootDto = commentMapper.toResponseDTO(rootComment);
            // Fetch replies recursively *and enrich them*
            rootDto.setReplies(fetchAndEnrichRepliesRecursive(rootComment.getCommentId()));
            // Enrich the root comment itself
            commentTree.add(enrichCommentShallow(rootDto)); // Enrich root after replies are set
        }

        log.info("Retrieved comment tree for target: {} of type: {} with {} root comments",
                targetId, targetType, commentTree.size());

        return commentTree;
    }

    // Modified recursive fetch to also enrich replies as they are fetched
    private List<CommentResponseDTO> fetchAndEnrichRepliesRecursive(String commentId) {
        List<CommentEntity> directReplies = commentRepository.findByParentCommentId(
                commentId, Pageable.unpaged()).getContent();

        if (directReplies.isEmpty()) {
            return new ArrayList<>();
        }

        List<CommentResponseDTO> repliesDto = new ArrayList<>();
        for (CommentEntity reply : directReplies) {
            CommentResponseDTO replyDto = commentMapper.toResponseDTO(reply);
            // Recursive call for this reply's children
            replyDto.setReplies(fetchAndEnrichRepliesRecursive(reply.getCommentId()));
             // Enrich this reply DTO *after* its own children have been processed
            repliesDto.add(enrichCommentShallow(replyDto));
        }
        return repliesDto;
    }


    @Transactional
    public CommentResponseDTO updateComment(String commentId, CommentBaseDTO dto) {
        validateId(commentId, "Comment ID");

        CommentEntity comment = commentRepository.findByCommentId(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "commentId", commentId));

        boolean changed = false;
        if (dto.getContent() != null && !dto.getContent().equals(comment.getContent())) {
             comment.setContent(dto.getContent());
             changed = true;
        }
        if (dto.getStatus() != null && !dto.getStatus().equals(comment.getStatus())) {
            comment.setStatus(dto.getStatus());
             changed = true;
        }

        // Only update 'edited' and 'updated' if something actually changed
        if(changed) {
            comment.setEdited(true);
            comment.setUpdated(new Date());
            log.info("Updating comment with ID: {}", commentId);
            comment = commentRepository.save(comment);
        } else {
             log.info("No changes detected for comment update with ID: {}", commentId);
        }


        return enrichComment(commentMapper.toResponseDTO(comment));
    }

    @Transactional
    public void deleteComment(String commentId) { // Consider returning void or a status DTO
        validateId(commentId, "Comment ID");

        CommentEntity comment = commentRepository.findByCommentId(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "commentId", commentId));

        // Soft delete: Mark as DELETED
        // We could also potentially clear the content or handle replies (e.g., mark them as deleted too, or re-parent)
        comment.setStatus("DELETED");
        comment.setContent("[Comment deleted]"); // Optional: Clear content
        comment.setUpdated(new Date());
        commentRepository.save(comment);

        log.info("Marked comment as DELETED with ID: {}", commentId);

        // Note: You might want to handle cascading deletes/status changes for replies here or in a separate job.
        // For now, replies will still exist but point to a DELETED parent.
    }


    public CommentResponseDTO flagComment(String commentId, String reason) {
        validateId(commentId, "Comment ID");
        // You might want to validate or store the reason

        CommentEntity comment = commentRepository.findByCommentId(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "commentId", commentId));

        comment.setStatus("FLAGGED");
        comment.setUpdated(new Date());

        log.info("Flagging comment with ID: {}. Reason: {}", commentId, reason);
        CommentEntity updatedComment = commentRepository.save(comment);
        return enrichComment(commentMapper.toResponseDTO(updatedComment));
    }

    public Page<CommentResponseDTO> getCommentsByStatus(String status, Pageable pageable) {
        validateId(status, "Status");
        Page<CommentEntity> comments = commentRepository.findByStatus(status, pageable);
        return comments.map(commentMapper::toResponseDTO).map(this::enrichComment);
    }

    public Page<CommentResponseDTO> searchCommentsByContent(String query, Pageable pageable) {
        validateId(query, "Search query");
        Page<CommentEntity> comments = commentRepository.findByContentContainingIgnoreCase(query, pageable);
        return comments.map(commentMapper::toResponseDTO).map(this::enrichComment);
    }

    public List<CommentResponseDTO> getPopularComments(String targetId, String targetType, int limit) {
         validateId(targetId, "Target ID");
         validateId(targetType, "Target type");
         if (limit <= 0) {
             throw new ValidationException("Limit must be greater than zero");
         }

        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "likesCount"));
        List<CommentEntity> comments = commentRepository.findByTargetIdAndTargetTypeOrderByLikesCountDesc(
                targetId, targetType, pageable);

        return comments.stream()
                .map(commentMapper::toResponseDTO)
                .map(this::enrichComment) // Enrich popular comments too
                .collect(Collectors.toList());
    }


    // --- Enrichment Logic ---

    /**
     * Enriches a single comment DTO with author details and recursively enriches its replies.
     * Be cautious with deep recursion or large numbers of comments.
     */
    public CommentResponseDTO enrichComment(CommentResponseDTO comment) {
        if (comment == null) return null;

        // Enrich the comment itself (shallow enrichment)
        enrichCommentShallow(comment);

        // Recursively enrich replies if they exist
        if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
            List<CommentResponseDTO> enrichedReplies = new ArrayList<>();
            for (CommentResponseDTO reply : comment.getReplies()) {
                // Recursive call ensures the entire sub-tree is enriched
                enrichedReplies.add(enrichComment(reply));
            }
            comment.setReplies(enrichedReplies);
        }
        return comment;
    }

     /**
     * Enriches a single comment DTO with author details WITHOUT enriching its replies.
     * Useful for enriching lists or pages where recursion is handled separately.
     */
    private CommentResponseDTO enrichCommentShallow(CommentResponseDTO comment) {
        if (comment == null || comment.getAuthorId() == null) {
            return comment;
        }

        // Placeholder: In a real scenario, avoid calling gRPC for every single comment individually.
        // Batch fetch author IDs for better performance, especially in lists/pages/trees.
        // For simplicity in this example, we call it for each one.
        try {
            List<AccountInfoResponse> accountInfos = contentToAccountServiceClient.getAccountInfos(
                    List.of(comment.getAuthorId()));
            log.debug("Fetched account info for authorId: {}", comment.getAuthorId());
            log.debug("Fetched account info for authorId: {}", accountInfos);

            if (!accountInfos.isEmpty()) {
                AccountInfoResponse accountInfo = accountInfos.get(0);
                comment.setAuthorName(accountInfo.getAccountAlias());
                comment.setAuthorAvatar(accountInfo.getAccountAvatar());
            } else {
                 log.warn("No account info found for authorId: {}", comment.getAuthorId());
                 // Keep defaults set in DTO
            }
        } catch (Exception e) {
             log.error("Failed to fetch account info for authorId: {}", comment.getAuthorId(), e);
             // Keep defaults set in DTO
        }

        return comment;
    }
}