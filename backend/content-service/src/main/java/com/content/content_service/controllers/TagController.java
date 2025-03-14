<<<<<<< HEAD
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
=======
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
import org.springframework.web.context.request.ServletWebRequest;

import com.content.content_service.dtos.TagDTO.TagBaseDTO;
import com.content.content_service.dtos.TagDTO.TagCreateDTO;
import com.content.content_service.dtos.TagDTO.TagResponseDTO;
import com.content.content_service.responses.ApiResponse;
import com.content.content_service.services.TagService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/tag")
@RequiredArgsConstructor
@Tag(name = "Tag", description = "Tag management endpoints")
public class TagController {

    private final TagService tagService;

    @PostMapping
    public ResponseEntity<ApiResponse<TagResponseDTO>> createTag(
            @Parameter(description = "Tag details to create", required = true, schema = @Schema(implementation = TagCreateDTO.class))
            @Valid @RequestBody TagCreateDTO tag,
            ServletWebRequest request) {
        log.info("POST /api/v1/tag {}", tag);
        TagResponseDTO createdTag = tagService.createTag(tag);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(createdTag, request.getRequest().getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResponseDTO>> getTagById(
            @Parameter(description = "Tag ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("GET /api/v1/tag/{}", id);
        TagResponseDTO tag = tagService.getTagById(new ObjectId(id));
        return ResponseEntity
                .ok(ApiResponse.success(tag, request.getRequest().getRequestURI()));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ApiResponse<TagResponseDTO>> getTagByName(
            @Parameter(description = "Tag name", required = true)
            @PathVariable String name,
            ServletWebRequest request) {
        log.info("GET /api/v1/tag/name/{}", name);
        TagResponseDTO tag = tagService.getTagByName(name);
        return ResponseEntity
                .ok(ApiResponse.success(tag, request.getRequest().getRequestURI()));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<TagResponseDTO>> getTagBySlug(
            @Parameter(description = "Tag slug", required = true)
            @PathVariable String slug,
            ServletWebRequest request) {
        log.info("GET /api/v1/tag/slug/{}", slug);
        TagResponseDTO tag = tagService.getTagBySlug(slug);
        return ResponseEntity
                .ok(ApiResponse.success(tag, request.getRequest().getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TagResponseDTO>>> getAllTags(
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field", required = false)
            @RequestParam(defaultValue = "name") String sort,
            @Parameter(description = "Sort direction", required = false)
            @RequestParam(defaultValue = "asc") String direction,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/tag?page={}&size={}&sort={}&direction={}", page, size, sort, direction);
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        Page<TagResponseDTO> tags = tagService.getAllTags(pageable);
        return ResponseEntity
                .ok(ApiResponse.success(tags, request.getRequest().getRequestURI()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<Page<TagResponseDTO>>> getActiveTags(
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field", required = false)
            @RequestParam(defaultValue = "name") String sort,
            @Parameter(description = "Sort direction", required = false)
            @RequestParam(defaultValue = "asc") String direction,
            ServletWebRequest request) {

        log.info("GET /api/v1/tag/active?page={}&size={}&sort={}&direction={}", page, size, sort, direction);
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<TagResponseDTO> tags = tagService.getActiveTags(pageable);
        return ResponseEntity
                .ok(ApiResponse.success(tags, request.getRequest().getRequestURI()));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<TagResponseDTO>>> getAllTagsList(ServletWebRequest request) {
        log.info("GET /api/v1/tag/all");
        List<TagResponseDTO> tags = tagService.getAllTags();
        return ResponseEntity
                .ok(ApiResponse.success(tags, request.getRequest().getRequestURI()));
    }

    @GetMapping("/active/list")
    public ResponseEntity<ApiResponse<List<TagResponseDTO>>> getActiveTagsList(ServletWebRequest request) {
        log.info("GET /api/v1/tag/active/list");
        List<TagResponseDTO> tags = tagService.getActiveTags();
        return ResponseEntity
                .ok(ApiResponse.success(tags, request.getRequest().getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResponseDTO>> updateTag(
            @Parameter(description = "Tag ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Updated tag details", required = true, schema = @Schema(implementation = TagBaseDTO.class))
            @Valid @RequestBody TagBaseDTO tagDetails,
            ServletWebRequest request) {
        
        log.info("PUT /api/v1/tag/{}", id);
        TagResponseDTO updatedTag = tagService.updateTag(id, tagDetails);
        return ResponseEntity
                .ok(ApiResponse.success(updatedTag, request.getRequest().getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTag(
            @Parameter(description = "Tag ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        
        log.info("DELETE /api/v1/tag/{}", id);
        tagService.deleteTag(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<TagResponseDTO>> softDeleteTag(
            @Parameter(description = "Tag ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        
        log.info("PATCH /api/v1/tag/{}/deactivate", id);
        TagResponseDTO tag = tagService.softDeleteTag(id);
        return ResponseEntity
                .ok(ApiResponse.success(tag, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/increment-usage")
    public ResponseEntity<ApiResponse<TagResponseDTO>> incrementUsageCount(
            @Parameter(description = "Tag ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        
        log.info("PATCH /api/v1/tag/{}/increment-usage", id);
        TagResponseDTO tag = tagService.incrementUsageCount(id);
        return ResponseEntity
                .ok(ApiResponse.success(tag, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/decrement-usage")
    public ResponseEntity<ApiResponse<TagResponseDTO>> decrementUsageCount(
            @Parameter(description = "Tag ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        
        log.info("PATCH /api/v1/tag/{}/decrement-usage", id);
        TagResponseDTO tag = tagService.decrementUsageCount(id);
        return ResponseEntity
                .ok(ApiResponse.success(tag, request.getRequest().getRequestURI()));
    }

    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<List<TagResponseDTO>>> getPopularTags(
            @Parameter(description = "Limit number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/tag/popular?limit={}", limit);
        List<TagResponseDTO> tags = tagService.getPopularTags(limit);
        return ResponseEntity
                .ok(ApiResponse.success(tags, request.getRequest().getRequestURI()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<TagResponseDTO>>> searchTagsByName(
            @Parameter(description = "Search query", required = true)
            @RequestParam String query,
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "20") int size,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/tag/search?query={}&page={}&size={}", query, page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<TagResponseDTO> tags = tagService.searchTagsByName(query, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(tags, request.getRequest().getRequestURI()));
    }

    @GetMapping("/usage-threshold/{threshold}")
    public ResponseEntity<ApiResponse<List<TagResponseDTO>>> getTagsWithMinimumUsage(
            @Parameter(description = "Usage threshold", required = true)
            @PathVariable int threshold,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/tag/usage-threshold/{}", threshold);
        List<TagResponseDTO> tags = tagService.getTagsWithMinimumUsage(threshold);
        return ResponseEntity
                .ok(ApiResponse.success(tags, request.getRequest().getRequestURI()));
    }

    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<List<TagResponseDTO>>> createTagsFromNames(
            @Parameter(description = "List of tag names", required = true)
            @RequestBody List<String> tagNames,
            ServletWebRequest request) {
        
        log.info("POST /api/v1/tag/batch with {} tag names", tagNames.size());
        List<TagResponseDTO> createdTags = tagService.createTagsFromNames(tagNames);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(createdTags, request.getRequest().getRequestURI()));
    }
>>>>>>> feat/be/VERSE-4
}