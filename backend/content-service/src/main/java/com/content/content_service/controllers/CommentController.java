package com.content.content_service.controllers;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.content.content_service.dtos.CommentDTO.CommentBaseDTO;
import com.content.content_service.dtos.CommentDTO.CommentCreateDTO;
import com.content.content_service.dtos.CommentDTO.CommentResponseDTO;
import com.content.content_service.services.CommentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponseDTO> createComment(@Valid @RequestBody CommentCreateDTO comment) {
        return new ResponseEntity<>(commentService.createComment(comment), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommentResponseDTO> getCommentById(@PathVariable String id) {
        return ResponseEntity.ok(commentService.getCommentById(id));
    }

    @GetMapping("/target/{targetId}/type/{targetType}")
    public ResponseEntity<Page<CommentResponseDTO>> getCommentsByTarget(
            @PathVariable String targetId,
            @PathVariable String targetType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "created") String sort,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        return ResponseEntity.ok(commentService.getCommentsByTarget(targetId, targetType, pageable));
    }

    @GetMapping("/{id}/replies")
    public ResponseEntity<Page<CommentResponseDTO>> getRepliesForComment(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(commentService.getRepliesForComment(id, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommentResponseDTO> updateComment(
            @PathVariable String id,
            @Valid @RequestBody CommentBaseDTO commentDetails) {

        return ResponseEntity.ok(commentService.updateComment(id, commentDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable String id) {
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/like")
    public ResponseEntity<CommentResponseDTO> incrementLikes(@PathVariable String id) {
        return ResponseEntity.ok(commentService.incrementLikes(id));
    }

    @PatchMapping("/{id}/unlike")
    public ResponseEntity<CommentResponseDTO> decrementLikes(@PathVariable String id) {
        return ResponseEntity.ok(commentService.decrementLikes(id));
    }

    @PatchMapping("/{id}/flag")
    public ResponseEntity<CommentResponseDTO> flagComment(
            @PathVariable String id,
            @RequestParam(required = false) String reason) {

        return ResponseEntity.ok(commentService.flagComment(id, reason));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Page<CommentResponseDTO>> getCommentsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(commentService.getCommentsByStatus(status, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<CommentResponseDTO>> searchCommentsByContent(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(commentService.searchCommentsByContent(query, pageable));
    }

    @GetMapping("/popular")
    public ResponseEntity<List<CommentResponseDTO>> getPopularComments(
            @RequestParam String targetId,
            @RequestParam String targetType,
            @RequestParam(defaultValue = "5") int limit) {

        return ResponseEntity.ok(commentService.getPopularComments(targetId, targetType, limit));
    }
}