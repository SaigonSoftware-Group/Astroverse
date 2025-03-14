<<<<<<< HEAD
package com.content.content_service.controllers;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.content.content_service.models.ChapterEntity;
import com.content.content_service.services.ChapterService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/chapter")
@RequiredArgsConstructor
public class ChapterController {

    private final ChapterService chapterService;

    @PostMapping
    public ResponseEntity<ChapterEntity> createChapter(@RequestBody ChapterEntity chapter) {
        return new ResponseEntity<>(chapterService.createChapter(chapter), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChapterEntity> getChapterById(@PathVariable String id) {
        return ResponseEntity.ok(chapterService.getChapterById(new ObjectId(id)));
    }

    @GetMapping("/story/{storyId}")
    public ResponseEntity<List<ChapterEntity>> getAllChaptersByStoryId(@PathVariable String storyId) {
        return ResponseEntity.ok(chapterService.getChaptersByStoryId(new ObjectId(storyId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChapterEntity> updateChapter(
            @PathVariable String id,
            @RequestBody ChapterEntity chapterDetails) {
        return ResponseEntity.ok(chapterService.updateChapter(new ObjectId(id), chapterDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChapter(@PathVariable String id) {
        chapterService.deleteChapter(new ObjectId(id));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<ChapterEntity> publishChapter(@PathVariable String id) {
        return ResponseEntity.ok(chapterService.publishChapter(new ObjectId(id)));
    }

    @PatchMapping("/{id}/view")
    public ResponseEntity<ChapterEntity> incrementViewCount(@PathVariable String id) {
        return ResponseEntity.ok(chapterService.incrementViewCount(new ObjectId(id)));
    }

    @GetMapping("/story/{storyId}/status/{status}")
    public ResponseEntity<List<ChapterEntity>> getChaptersByStatus(
            @PathVariable String storyId,
            @PathVariable String status) {
        return ResponseEntity.ok(chapterService.getChaptersByStatus(new ObjectId(storyId), status));
    }

    @PatchMapping("/{id}/premium/{isPremium}")
    public ResponseEntity<ChapterEntity> togglePremiumStatus(
            @PathVariable String id,
            @PathVariable boolean isPremium) {
        return ResponseEntity.ok(chapterService.togglePremiumStatus(new ObjectId(id), isPremium));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ChapterEntity>> searchChaptersByTitle(@RequestParam String query) {
        return ResponseEntity.ok(chapterService.searchChaptersByTitle(query));
    }

    @GetMapping("/popular")
    public ResponseEntity<List<ChapterEntity>> getPopularChapters(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(chapterService.getPopularChapters(limit));
    }

    @PutMapping("/story/{storyId}/reorder")
    public ResponseEntity<Void> updateChaptersOrder(
            @PathVariable String storyId,
            @RequestBody List<ChapterEntity> chapters) {
        chapterService.updateChaptersOrder(chapters);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/story/{storyId}/first")
    public ResponseEntity<ChapterEntity> getFirstChapter(@PathVariable String storyId) {
        return ResponseEntity.ok(chapterService.getFirstChapter(new ObjectId(storyId)));
    }

    @GetMapping("/story/{storyId}/last")
    public ResponseEntity<ChapterEntity> getLastChapter(@PathVariable String storyId) {
        return ResponseEntity.ok(chapterService.getLastChapter(new ObjectId(storyId)));
    }
=======
package com.content.content_service.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;

import com.content.content_service.dtos.ChapterDTO.ChapterBaseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterCreateDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterResponseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterSummaryDTO;
import com.content.content_service.responses.ApiResponse;
import com.content.content_service.services.ChapterService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/chapter")
@RequiredArgsConstructor
public class ChapterController {

    private final ChapterService chapterService;

    @PostMapping
    public ResponseEntity<ApiResponse<ChapterResponseDTO>> createChapter(
            @Parameter(description = "Chapter details to create", required = true, schema = @Schema(implementation = ChapterCreateDTO.class))
            @Valid @RequestBody ChapterCreateDTO chapter,
            ServletWebRequest request) {
        log.info("POST /api/v1/chapter {}", chapter);
        ChapterResponseDTO createdChapter = chapterService.createChapter(chapter);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(createdChapter, request.getRequest().getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ChapterResponseDTO>> getChapterById(
            @Parameter(description = "Chapter ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("GET /api/v1/chapter/{}", id);
        ChapterResponseDTO chapter = chapterService.getChapterById(id);
        return ResponseEntity
                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
    }

    @GetMapping("/novel/{novelId}")
    public ResponseEntity<ApiResponse<List<ChapterSummaryDTO>>> getAllChaptersByStoryId(
            @Parameter(description = "Novel ID", required = true)
            @PathVariable String novelId,
            ServletWebRequest request) {
        log.info("GET /api/v1/chapter/novel/{}", novelId);
        List<ChapterSummaryDTO> chapters = chapterService.getChaptersByNovelId(novelId);
        return ResponseEntity
                .ok(ApiResponse.success(chapters, request.getRequest().getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ChapterResponseDTO>> updateChapter(
            @Parameter(description = "Chapter ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Updated chapter details", required = true, schema = @Schema(implementation = ChapterBaseDTO.class))
            @Valid @RequestBody ChapterBaseDTO chapterDetails,
            ServletWebRequest request) {
        log.info("PUT /api/v1/chapter/{}", id);
        ChapterResponseDTO updatedChapter = chapterService.updateChapter(id, chapterDetails);
        return ResponseEntity
                .ok(ApiResponse.success(updatedChapter, request.getRequest().getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteChapter(
            @Parameter(description = "Chapter ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("DELETE /api/v1/chapter/{}", id);
        chapterService.deleteChapter(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<ChapterResponseDTO>> publishChapter(
            @Parameter(description = "Chapter ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("PATCH /api/v1/chapter/{}/publish", id);
        ChapterResponseDTO chapter = chapterService.publishChapter(id);
        return ResponseEntity
                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/view")
    public ResponseEntity<ApiResponse<ChapterResponseDTO>> incrementViewCount(
            @Parameter(description = "Chapter ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("PATCH /api/v1/chapter/{}/view", id);
        ChapterResponseDTO chapter = chapterService.incrementViewCount(id);
        return ResponseEntity
                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
    }

    @GetMapping("/novel/{novelId}/status/{status}")
    public ResponseEntity<ApiResponse<List<ChapterResponseDTO>>> getChaptersByStatus(
            @Parameter(description = "Novel ID", required = true)
            @PathVariable String novelId,
            @Parameter(description = "Chapter status", required = true)
            @PathVariable String status,
            ServletWebRequest request) {
        log.info("GET /api/v1/chapter/novel/{}/status/{}", novelId, status);
        List<ChapterResponseDTO> chapters = chapterService.getChaptersByStatus(novelId, status);
        return ResponseEntity
                .ok(ApiResponse.success(chapters, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/premium/{isPremium}")
    public ResponseEntity<ApiResponse<ChapterResponseDTO>> togglePremiumStatus(
            @Parameter(description = "Chapter ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Premium status flag", required = true)
            @PathVariable boolean isPremium,
            ServletWebRequest request) {
        log.info("PATCH /api/v1/chapter/{}/premium/{}", id, isPremium);
        ChapterResponseDTO chapter = chapterService.togglePremiumStatus(id, isPremium);
        return ResponseEntity
                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<ChapterResponseDTO>>> searchChaptersByTitle(
            @Parameter(description = "Search query", required = true)
            @RequestParam String query,
            ServletWebRequest request) {
        log.info("GET /api/v1/chapter/search?query={}", query);
        List<ChapterResponseDTO> chapters = chapterService.searchChaptersByTitle(query);
        return ResponseEntity
                .ok(ApiResponse.success(chapters, request.getRequest().getRequestURI()));
    }

    @GetMapping("/popular")
    public ResponseEntity<ApiResponse<List<ChapterResponseDTO>>> getPopularChapters(
            @Parameter(description = "Limit number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/chapter/popular?limit={}", limit);
        List<ChapterResponseDTO> chapters = chapterService.getPopularChapters(limit);
        return ResponseEntity
                .ok(ApiResponse.success(chapters, request.getRequest().getRequestURI()));
    }

    @PutMapping("/novel/{novelId}/reorder")
    public ResponseEntity<ApiResponse<Void>> updateChaptersOrder(
            @Parameter(description = "Novel ID", required = true)
            @PathVariable String novelId,
            @Parameter(description = "Ordered list of chapter IDs", required = true)
            @RequestBody List<String> chapterIds,
            ServletWebRequest request) {
        log.info("PUT /api/v1/chapter/novel/{}/reorder", novelId);
        chapterService.updateChaptersOrder(chapterIds);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
    }

    @GetMapping("/novel/{novelId}/first")
    public ResponseEntity<ApiResponse<ChapterResponseDTO>> getFirstChapter(
            @Parameter(description = "Novel ID", required = true)
            @PathVariable String novelId,
            ServletWebRequest request) {
        log.info("GET /api/v1/chapter/novel/{}/first", novelId);
        ChapterResponseDTO chapter = chapterService.getFirstChapter(novelId);
        return ResponseEntity
                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
    }

    @GetMapping("/novel/{novelId}/last")
    public ResponseEntity<ApiResponse<ChapterResponseDTO>> getLastChapter(
            @Parameter(description = "Novel ID", required = true)
            @PathVariable String novelId,
            ServletWebRequest request) {
        log.info("GET /api/v1/chapter/novel/{}/last", novelId);
        ChapterResponseDTO chapter = chapterService.getLastChapter(novelId);
        return ResponseEntity
                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
    }
>>>>>>> feat/be/VERSE-4
}