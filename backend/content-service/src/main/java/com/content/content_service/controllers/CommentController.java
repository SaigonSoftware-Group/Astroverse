<<<<<<< HEAD
package com.content.content_service.controllers;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.content.content_service.models.CommentEntity;
import com.content.content_service.services.CommentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentEntity> createComment(@RequestBody CommentEntity comment) {
        return new ResponseEntity<>(commentService.createComment(comment), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommentEntity> getCommentById(@PathVariable String id) {
        return ResponseEntity.ok(commentService.getCommentById(new ObjectId(id)));
    }

    @GetMapping("/target/{targetId}/type/{targetType}")
    public ResponseEntity<Page<CommentEntity>> getCommentsByTarget(
            @PathVariable String targetId,
            @PathVariable String targetType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "created") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        return ResponseEntity.ok(commentService.getCommentsByTarget(
                new ObjectId(targetId), targetType, pageable));
    }

    @GetMapping("/{id}/replies")
    public ResponseEntity<Page<CommentEntity>> getRepliesForComment(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(commentService.getRepliesForComment(new ObjectId(id), pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentEntity> updateComment(
            @PathVariable String id,
            @RequestBody Map<String, String> payload) {

        return ResponseEntity.ok(commentService.updateComment(
                new ObjectId(id), payload.get("content")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable String id) {
        commentService.deleteComment(new ObjectId(id));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/like")
    public ResponseEntity<CommentEntity> incrementLikes(@PathVariable String id) {
        return ResponseEntity.ok(commentService.incrementLikes(new ObjectId(id)));
    }

    @PatchMapping("/{id}/unlike")
    public ResponseEntity<CommentEntity> decrementLikes(@PathVariable String id) {
        return ResponseEntity.ok(commentService.decrementLikes(new ObjectId(id)));
    }

    @PatchMapping("/{id}/flag")
    public ResponseEntity<CommentEntity> flagComment(
            @PathVariable String id,
            @RequestBody Map<String, String> payload) {

        return ResponseEntity.ok(commentService.flagComment(
                new ObjectId(id), payload.get("reason")));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<CommentEntity>> getCommentsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(commentService.getCommentsByStatus(status, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<CommentEntity>> searchCommentsByContent(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(commentService.searchCommentsByContent(query, pageable));
    }

    @GetMapping("/popular")
    public ResponseEntity<List<CommentEntity>> getPopularComments(
            @RequestParam String targetId,
            @RequestParam String targetType,
            @RequestParam(defaultValue = "5") int limit) {

        return ResponseEntity.ok(commentService.getPopularComments(
                new ObjectId(targetId), targetType, limit));
    }
=======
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
>>>>>>> feat/be/VERSE-4
}