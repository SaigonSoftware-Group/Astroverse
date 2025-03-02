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
}