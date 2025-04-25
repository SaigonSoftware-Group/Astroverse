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

    @PostMapping
    public ResponseEntity<ApiResponse<CommentResponseDTO>> createComment(
            @Parameter(description = "Comment details to create", required = true, schema = @Schema(implementation = CommentCreateDTO.class))
            @Valid @RequestBody CommentCreateDTO comment,
            ServletWebRequest request) {
        log.info("POST /api/v1/comment {}", comment);
        CommentResponseDTO created = commentService.createComment(comment);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(created, request.getRequest().getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> getCommentById(
            @Parameter(description = "Comment ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("GET /api/v1/comment/{}", id);
        CommentResponseDTO comment = commentService.getCommentById(id);
        return ResponseEntity
                .ok(ApiResponse.success(comment, request.getRequest().getRequestURI()));
    }
    
    @GetMapping("/target/{targetId}/type/{targetType}/tree")
    public ResponseEntity<ApiResponse<List<CommentResponseDTO>>> getCommentsTreeByTarget(
            @Parameter(description = "Target ID (e.g. novel ID, chapter ID)", required = true)
            @PathVariable String targetId,
            @Parameter(description = "Target type (e.g. NOVEL, CHAPTER)", required = true)
            @PathVariable String targetType,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/comment/target/{}/type/{}/tree", targetId, targetType);
        
        List<CommentResponseDTO> commentTree = commentService.getCommentsTreeByTarget(targetId, targetType);
        
        return ResponseEntity
                .ok(ApiResponse.success(commentTree, request.getRequest().getRequestURI()));
    }

    @GetMapping("/target/{targetId}/type/{targetType}")
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> getCommentsByTarget(
            @Parameter(description = "Target ID (e.g. novel ID, chapter ID)", required = true)
            @PathVariable String targetId,
            @Parameter(description = "Target type (e.g. NOVEL, CHAPTER)", required = true)
            @PathVariable String targetType,
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field", required = false)
            @RequestParam(defaultValue = "created") String sort,
            @Parameter(description = "Sort direction", required = false)
            @RequestParam(defaultValue = "desc") String direction,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/comment/target/{}/type/{}?page={}&size={}&sort={}&direction={}", 
                targetId, targetType, page, size, sort, direction);
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<CommentResponseDTO> comments = commentService.getCommentsByTarget(targetId, targetType, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(comments, request.getRequest().getRequestURI()));
    }

    @GetMapping("/{id}/replies")
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> getRepliesForComment(
            @Parameter(description = "Comment ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "10") int size,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/comment/{}/replies?page={}&size={}", id, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<CommentResponseDTO> replies = commentService.getRepliesForComment(id, pageable);
        
        return ResponseEntity
                .ok(ApiResponse.success(replies, request.getRequest().getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> updateComment(
            @Parameter(description = "Comment ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Updated comment details", required = true, schema = @Schema(implementation = CommentBaseDTO.class))
            @Valid @RequestBody CommentBaseDTO commentDetails,
            ServletWebRequest request) {
        
        log.info("PUT /api/v1/comment/{}", id);
        CommentResponseDTO updated = commentService.updateComment(id, commentDetails);
        
        return ResponseEntity
                .ok(ApiResponse.success(updated, request.getRequest().getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @Parameter(description = "Comment ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        
        log.info("DELETE /api/v1/comment/{}", id);
        commentService.deleteComment(id);
        
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/like")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> incrementLikes(
            @Parameter(description = "Comment ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        
        log.info("PATCH /api/v1/comment/{}/like", id);
        CommentResponseDTO comment = commentService.incrementLikes(id);
        
        return ResponseEntity
                .ok(ApiResponse.success(comment, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/unlike")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> decrementLikes(
            @Parameter(description = "Comment ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        
        log.info("PATCH /api/v1/comment/{}/unlike", id);
        CommentResponseDTO comment = commentService.decrementLikes(id);
        
        return ResponseEntity
                .ok(ApiResponse.success(comment, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/flag")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> flagComment(
            @Parameter(description = "Comment ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Reason for flagging", required = false)
            @RequestParam(required = false) String reason,
            ServletWebRequest request) {
        
        log.info("PATCH /api/v1/comment/{}/flag?reason={}", id, reason);
        CommentResponseDTO comment = commentService.flagComment(id, reason);
        
        return ResponseEntity
                .ok(ApiResponse.success(comment, request.getRequest().getRequestURI()));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> getCommentsByStatus(
            @Parameter(description = "Comment status", required = true)
            @PathVariable String status,
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "10") int size,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/comment/status/{}?page={}&size={}", status, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<CommentResponseDTO> comments = commentService.getCommentsByStatus(status, pageable);
        
        return ResponseEntity
                .ok(ApiResponse.success(comments, request.getRequest().getRequestURI()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<CommentResponseDTO>>> searchCommentsByContent(
            @Parameter(description = "Search query", required = true)
            @RequestParam String query,
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "10") int size,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/comment/search?query={}&page={}&size={}", query, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<CommentResponseDTO> comments = commentService.searchCommentsByContent(query, pageable);
        
        return ResponseEntity
                .ok(ApiResponse.success(comments, request.getRequest().getRequestURI()));
    }

    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<List<CommentResponseDTO>>> getPopularComments(
            @Parameter(description = "Target ID", required = true)
            @RequestParam String targetId,
            @Parameter(description = "Target type", required = true)
            @RequestParam String targetType,
            @Parameter(description = "Limit number of results", required = false)
            @RequestParam(defaultValue = "5") int limit,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/comment/popular?targetId={}&targetType={}&limit={}", 
                targetId, targetType, limit);
        
        List<CommentResponseDTO> comments = commentService.getPopularComments(targetId, targetType, limit);
        
        return ResponseEntity
                .ok(ApiResponse.success(comments, request.getRequest().getRequestURI()));
    }
}