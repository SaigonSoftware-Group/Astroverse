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

import com.content.content_service.dtos.TagDTO.TagBaseDTO;
import com.content.content_service.dtos.TagDTO.TagCreateDTO;
import com.content.content_service.dtos.TagDTO.TagResponseDTO;
import com.content.content_service.services.TagService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/tag")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @PostMapping
    public ResponseEntity<TagResponseDTO> createTag(@Valid @RequestBody TagCreateDTO tag) {
        return new ResponseEntity<>(tagService.createTag(tag), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TagResponseDTO> getTagById(@PathVariable String id) {
        return ResponseEntity.ok(tagService.getTagById(new ObjectId(id)));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<TagResponseDTO> getTagByName(@PathVariable String name) {
        return ResponseEntity.ok(tagService.getTagByName(name));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<TagResponseDTO> getTagBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(tagService.getTagBySlug(slug));
    }

    @GetMapping
    public ResponseEntity<Page<TagResponseDTO>> getAllTags(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        return ResponseEntity.ok(tagService.getAllTags(pageable));
    }

    @GetMapping("/active")
    public ResponseEntity<Page<TagResponseDTO>> getActiveTags(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        return ResponseEntity.ok(tagService.getActiveTags(pageable));
    }

    @GetMapping("/all")
    public ResponseEntity<List<TagResponseDTO>> getAllTagsList() {
        return ResponseEntity.ok(tagService.getAllTags());
    }

    @GetMapping("/active/list")
    public ResponseEntity<List<TagResponseDTO>> getActiveTagsList() {
        return ResponseEntity.ok(tagService.getActiveTags());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TagResponseDTO> updateTag(
            @PathVariable String id,
            @Valid @RequestBody TagBaseDTO tagDetails) {

        return ResponseEntity.ok(tagService.updateTag(id, tagDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable String id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<TagResponseDTO> softDeleteTag(@PathVariable String id) {
        return ResponseEntity.ok(tagService.softDeleteTag(id));
    }

    @PatchMapping("/{id}/increment-usage")
    public ResponseEntity<TagResponseDTO> incrementUsageCount(@PathVariable String id) {
        return ResponseEntity.ok(tagService.incrementUsageCount(id));
    }

    @PatchMapping("/{id}/decrement-usage")
    public ResponseEntity<TagResponseDTO> decrementUsageCount(@PathVariable String id) {
        return ResponseEntity.ok(tagService.decrementUsageCount(id));
    }

    @GetMapping("/popular")
    public ResponseEntity<List<TagResponseDTO>> getPopularTags(
            @RequestParam(defaultValue = "10") int limit) {

        return ResponseEntity.ok(tagService.getPopularTags(limit));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<TagResponseDTO>> searchTagsByName(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(tagService.searchTagsByName(query, pageable));
    }

    @GetMapping("/usage-threshold/{threshold}")
    public ResponseEntity<List<TagResponseDTO>> getTagsWithMinimumUsage(
            @PathVariable int threshold) {

        return ResponseEntity.ok(tagService.getTagsWithMinimumUsage(threshold));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<TagResponseDTO>> createTagsFromNames(@RequestBody List<String> tagNames) {
        return new ResponseEntity<>(tagService.createTagsFromNames(tagNames), HttpStatus.CREATED);
    }
}