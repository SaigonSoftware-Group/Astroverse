package com.content.content_service.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;

import com.content.content_service.dtos.CommentDTO.CommentBaseDTO;
import com.content.content_service.dtos.CommentDTO.CommentCreateDTO;
import com.content.content_service.dtos.CommentDTO.CommentResponseDTO;
import com.content.content_service.responses.ApiResponse;
import com.content.content_service.services.CommentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/comment")
@RequiredArgsConstructor
@Tag(name = "Comment", description = "Comment management endpoints")
public class CommentController {

    private final CommentService commentService;

    // --- Create ---
    @PostMapping
    @Operation(summary = "Create a new comment", description = "Creates a top-level comment or a reply to another comment.")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> createComment(
            @Parameter(description = "Comment details", required = true, schema = @Schema(implementation = CommentCreateDTO.class))
            @Valid @RequestBody CommentCreateDTO commentCreateDTO,
            ServletWebRequest request) {
        log.info("POST /api/v1/comment - Body: {}", commentCreateDTO);
        CommentResponseDTO createdComment = commentService.createComment(commentCreateDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(createdComment, request.getRequest().getRequestURI()));
    }

    // --- Read ---
    @GetMapping("/{id}")
    @Operation(summary = "Get a single comment by ID", description = "Retrieves details of a specific comment using its unique string ID.")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> getCommentById(
            @Parameter(description = "Unique string ID of the comment", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("GET /api/v1/comment/{}", id);
        CommentResponseDTO comment = commentService.getCommentById(id);
        return ResponseEntity
                .ok(ApiResponse.success(comment, request.getRequest().getRequestURI()));
    }

    @GetMapping("/target/{targetId}/type/{targetType}/tree")
    @Operation(summary = "Get comment tree for a target", description = "Retrieves all top-level comments for a specific target (e.g., story, chapter) along with their nested replies in a tree structure.")
    public ResponseEntity<ApiResponse<List<CommentResponseDTO>>> getCommentsTreeByTarget(
            @Parameter(description = "ID of the target entity (e.g., story ID, chapter ID)", required = true)
            @PathVariable String targetId,
            @Parameter(description = "Type of the target entity (e.g., STORY, CHAPTER)", required = true)
            @PathVariable String targetType,
            ServletWebRequest request) {
        log.info("GET /api/v1/comment/target/{}/type/{}/tree", targetId, targetType);
        List<CommentResponseDTO> commentTree = commentService.getCommentsTreeByTarget(targetId, targetType);
        return ResponseEntity
                .ok(ApiResponse.success(commentTree, request.getRequest().getRequestURI()));
    }

    @GetMapping("/target/{targetId}/type/{targetType}")
    @Operation(summary = "Get top-level comments for a target (paginated)", description = "Retrieves a paginated list of top-level comments (not replies) for a specific target.")
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> getCommentsByTarget(
            @Parameter(description = "ID of the target entity", required = true) @PathVariable String targetId,
            @Parameter(description = "Type of the target entity", required = true) @PathVariable String targetType,
            @Parameter(description = "Page number (0-based)", required = false) @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", required = false) @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field (e.g., 'created', 'likesCount')", required = false) @RequestParam(defaultValue = "created") String sort,
            @Parameter(description = "Sort direction ('asc' or 'desc')", required = false) @RequestParam(defaultValue = "desc") String direction,
            ServletWebRequest request) {
        log.info("GET /api/v1/comment/target/{}/type/{}?page={}&size={}&sort={}&direction={}",
                targetId, targetType, page, size, sort, direction);
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        Page<CommentResponseDTO> comments = commentService.getCommentsByTarget(targetId, targetType, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(comments, request.getRequest().getRequestURI()));
    }

    @GetMapping("/{id}/replies")
    @Operation(summary = "Get replies for a comment (paginated)", description = "Retrieves a paginated list of direct replies to a specific comment.")
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> getRepliesForComment(
            @Parameter(description = "Unique string ID of the parent comment", required = true) @PathVariable String id,
            @Parameter(description = "Page number (0-based)", required = false) @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", required = false) @RequestParam(defaultValue = "10") int size,
            // Add sorting for replies if needed, e.g., by creation date
            @Parameter(description = "Sort field (e.g., 'created')", required = false) @RequestParam(defaultValue = "created") String sort,
            @Parameter(description = "Sort direction ('asc' or 'desc')", required = false) @RequestParam(defaultValue = "asc") String direction,
            ServletWebRequest request) {
        log.info("GET /api/v1/comment/{}/replies?page={}&size={}&sort={}&direction={}", id, page, size, sort, direction);
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        Page<CommentResponseDTO> replies = commentService.getRepliesForComment(id, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(replies, request.getRequest().getRequestURI()));
    }

    // --- Update ---
    @PutMapping("/{id}")
    @Operation(summary = "Update a comment", description = "Updates the content or status of an existing comment.")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> updateComment(
            @Parameter(description = "Unique string ID of the comment to update", required = true) @PathVariable String id,
            @Parameter(description = "Updated comment data (only content and status can be updated here)", required = true, schema = @Schema(implementation = CommentBaseDTO.class))
            @Valid @RequestBody CommentBaseDTO commentDetails,
            ServletWebRequest request) {
        log.info("PUT /api/v1/comment/{} - Body: {}", id, commentDetails);
        CommentResponseDTO updatedComment = commentService.updateComment(id, commentDetails);
        return ResponseEntity
                .ok(ApiResponse.success(updatedComment, request.getRequest().getRequestURI()));
    }

    // --- Delete (Soft) ---
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a comment (soft delete)", description = "Marks a comment as 'DELETED'. The comment data is retained but typically filtered out from normal views.")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @Parameter(description = "Unique string ID of the comment to delete", required = true) @PathVariable String id,
            ServletWebRequest request) {
        log.info("DELETE /api/v1/comment/{}", id);
        commentService.deleteComment(id);
        // Return 204 No Content on successful deletion
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success(null, request.getRequest().getRequestURI()));
    }

    // --- Like / Unlike --- NEW Endpoints ---

    @PatchMapping("/{id}/like")
    @Operation(summary = "Like a comment", description = "Adds the specified user to the list of users who liked the comment and increments the like count.")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> likeComment(
            @Parameter(description = "Unique string ID of the comment to like", required = true) @PathVariable String id,
            // !!! SECURITY WARNING !!! In a real app, get userId from AuthenticationPrincipal or SecurityContextHolder
            @Parameter(description = "ID of the user performing the like (WARNING: Should be derived from authentication context)", required = true) @RequestParam String userId,
            ServletWebRequest request) {

        // String authenticatedUserId = ((UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername(); // Example
        // Or use @AuthenticationPrincipal CustomUserDetails user in method signature

        log.info("PATCH /api/v1/comment/{}/like - UserID: {}", id, userId); // Log user ID carefully if sensitive
        CommentResponseDTO comment = commentService.likeComment(id, userId);
        return ResponseEntity
                .ok(ApiResponse.success(comment, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/unlike")
    @Operation(summary = "Unlike a comment", description = "Removes the specified user from the list of users who liked the comment and decrements the like count.")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> unlikeComment(
            @Parameter(description = "Unique string ID of the comment to unlike", required = true) @PathVariable String id,
            // !!! SECURITY WARNING !!! In a real app, get userId from AuthenticationPrincipal or SecurityContextHolder
            @Parameter(description = "ID of the user performing the unlike (WARNING: Should be derived from authentication context)", required = true) @RequestParam String userId,
            ServletWebRequest request) {

        // String authenticatedUserId = ... // Get from auth context

        log.info("PATCH /api/v1/comment/{}/unlike - UserID: {}", id, userId); // Log user ID carefully if sensitive
        CommentResponseDTO comment = commentService.unlikeComment(id, userId);
        return ResponseEntity
                .ok(ApiResponse.success(comment, request.getRequest().getRequestURI()));
    }

    // --- Flag ---
    @PatchMapping("/{id}/flag")
    @Operation(summary = "Flag a comment", description = "Marks a comment as 'FLAGGED' for moderation review.")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> flagComment(
            @Parameter(description = "Unique string ID of the comment to flag", required = true) @PathVariable String id,
            @Parameter(description = "Optional reason for flagging", required = false) @RequestParam(required = false) String reason,
            ServletWebRequest request) {
        log.info("PATCH /api/v1/comment/{}/flag - Reason: {}", id, reason);
        CommentResponseDTO comment = commentService.flagComment(id, reason);
        return ResponseEntity
                .ok(ApiResponse.success(comment, request.getRequest().getRequestURI()));
    }

    // --- Admin/Moderation ---
    @GetMapping("/status/{status}")
    @Operation(summary = "Get comments by status (paginated)", description = "Retrieves comments based on their status (e.g., ACTIVE, FLAGGED, DELETED). Primarily for admin/moderation.")
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> getCommentsByStatus(
            @Parameter(description = "Comment status (e.g., ACTIVE, FLAGGED, DELETED)", required = true) @PathVariable String status,
            @Parameter(description = "Page number (0-based)", required = false) @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", required = false) @RequestParam(defaultValue = "10") int size,
            ServletWebRequest request) {
        log.info("GET /api/v1/comment/status/{}?page={}&size={}", status, page, size);
        Pageable pageable = PageRequest.of(page, size); // Add sorting if needed for moderation view
        Page<CommentResponseDTO> comments = commentService.getCommentsByStatus(status.toUpperCase(), pageable); // Ensure status is consistent case
        return ResponseEntity
                .ok(ApiResponse.success(comments, request.getRequest().getRequestURI()));
    }

    @GetMapping("/search")
    @Operation(summary = "Search comments by content (paginated)", description = "Performs a case-insensitive search for comments containing the given query string.")
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> searchCommentsByContent(
            @Parameter(description = "Search query string", required = true) @RequestParam String query,
            @Parameter(description = "Page number (0-based)", required = false) @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page", required = false) @RequestParam(defaultValue = "10") int size,
            ServletWebRequest request) {
        log.info("GET /api/v1/comment/search?query={}&page={}&size={}", query, page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<CommentResponseDTO> comments = commentService.searchCommentsByContent(query, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(comments, request.getRequest().getRequestURI()));
    }

    @GetMapping("/popular")
    @Operation(summary = "Get popular comments for a target", description = "Retrieves a list of top comments for a target, sorted by likes count descending.")
    public ResponseEntity<ApiResponse<List<CommentResponseDTO>>> getPopularComments(
            @Parameter(description = "ID of the target entity", required = true) @RequestParam String targetId,
            @Parameter(description = "Type of the target entity", required = true) @RequestParam String targetType,
            @Parameter(description = "Maximum number of popular comments to return", required = false) @RequestParam(defaultValue = "5") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/comment/popular?targetId={}&targetType={}&limit={}",
                targetId, targetType, limit);
        List<CommentResponseDTO> comments = commentService.getPopularComments(targetId, targetType, limit);
        return ResponseEntity
                .ok(ApiResponse.success(comments, request.getRequest().getRequestURI()));
    }
}