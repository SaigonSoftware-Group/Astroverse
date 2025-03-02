package com.content.content_service.controllers;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.content.content_service.models.TagEntity;
import com.content.content_service.services.TagService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/tag")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @PostMapping
    public ResponseEntity<TagEntity> createTag(@RequestBody TagEntity tag) {
        TagEntity createdTag = tagService.createTag(tag);
        if (createdTag == null) {
            return ResponseEntity.badRequest().build();
        }
        return new ResponseEntity<>(createdTag, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagEntity> getTagById(@PathVariable String id) {
        return ResponseEntity.ok(tagService.getTagById(new ObjectId(id)));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<TagEntity> getTagByName(@PathVariable String name) {
        return tagService.getTagByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<TagEntity> getTagBySlug(@PathVariable String slug) {
        return tagService.getTagBySlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<TagEntity>> getAllTags(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        return ResponseEntity.ok(tagService.getAllTags(pageable));
    }

    @GetMapping("/active")
    public ResponseEntity<Page<TagEntity>> getActiveTags(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(tagService.getActiveTags(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagEntity> updateTag(
            @PathVariable String id,
            @RequestBody TagEntity tagDetails) {

        return ResponseEntity.ok(tagService.updateTag(new ObjectId(id), tagDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable String id) {
        tagService.deleteTag(new ObjectId(id));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<TagEntity> softDeleteTag(@PathVariable String id) {
        return ResponseEntity.ok(tagService.softDeleteTag(new ObjectId(id)));
    }

    @PatchMapping("/{id}/increment-usage")
    public ResponseEntity<TagEntity> incrementUsageCount(@PathVariable String id) {
        return ResponseEntity.ok(tagService.incrementUsageCount(new ObjectId(id)));
    }

    @PatchMapping("/{id}/decrement-usage")
    public ResponseEntity<TagEntity> decrementUsageCount(@PathVariable String id) {
        return ResponseEntity.ok(tagService.decrementUsageCount(new ObjectId(id)));
    }

    @GetMapping("/popular")
    public ResponseEntity<List<TagEntity>> getPopularTags(
            @RequestParam(defaultValue = "10") int limit) {

        return ResponseEntity.ok(tagService.getPopularTags(limit));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<TagEntity>> searchTagsByName(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(tagService.searchTagsByName(query, pageable));
    }

    @GetMapping("/usage-threshold/{threshold}")
    public ResponseEntity<List<TagEntity>> getTagsWithMinimumUsage(
            @PathVariable int threshold) {

        return ResponseEntity.ok(tagService.getTagsWithMinimumUsage(threshold));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<TagEntity>> createTagsFromNames(@RequestBody List<String> tagNames) {
        return new ResponseEntity<>(tagService.createTagsFromNames(tagNames), HttpStatus.CREATED);
    }
}