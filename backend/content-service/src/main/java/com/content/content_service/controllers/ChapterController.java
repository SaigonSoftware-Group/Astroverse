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
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/chapter")
@RequiredArgsConstructor
@Tag(name = "Chapter", description = "Chapter management endpoints")
public class ChapterController {

        private final ChapterService chapterService;

        @PostMapping
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> createChapter(
                        @Parameter(description = "Chapter details to create", required = true, schema = @Schema(implementation = ChapterCreateDTO.class)) @Valid @RequestBody ChapterCreateDTO chapter,
                        ServletWebRequest request) {
                log.info("POST /api/v1/chapter {}", chapter);
                ChapterResponseDTO createdChapter = chapterService.createChapter(chapter);
                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(ApiResponse.created(createdChapter, request.getRequest().getRequestURI()));
        }

        @GetMapping("/{id}")
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> getChapterById(
                        @Parameter(description = "Chapter ID", required = true) @PathVariable String id,
                        ServletWebRequest request) {
                log.info("GET /api/v1/chapter/{}", id);
                ChapterResponseDTO chapter = chapterService.getChapterById(id);
                return ResponseEntity
                                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
        }

        @PostMapping("/batch")
        public ResponseEntity<ApiResponse<List<ChapterResponseDTO>>> getChaptersByIds(
                        @RequestBody List<String> chapterIds,
                        ServletWebRequest request) {
                log.info("POST /api/v1/chapter/batch with {} chapter IDs", chapterIds.size());
                List<ChapterResponseDTO> chapters = chapterService.getChaptersByIds(chapterIds);
                return ResponseEntity.ok(ApiResponse.success(chapters, request.getRequest().getRequestURI()));
        }

        @GetMapping("/novel/{novelId}")
        public ResponseEntity<ApiResponse<List<ChapterSummaryDTO>>> getAllChaptersByStoryId(
                        @Parameter(description = "Novel ID", required = true) @PathVariable String novelId,
                        ServletWebRequest request) {
                log.info("GET /api/v1/chapter/novel/{}", novelId);
                List<ChapterSummaryDTO> chapters = chapterService.getChaptersByNovelId(novelId);
                return ResponseEntity
                                .ok(ApiResponse.success(chapters, request.getRequest().getRequestURI()));
        }

        @PutMapping("/{id}")
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> updateChapter(
                        @Parameter(description = "Chapter ID", required = true) @PathVariable String id,
                        @Parameter(description = "Updated chapter details", required = true, schema = @Schema(implementation = ChapterBaseDTO.class)) @Valid @RequestBody ChapterBaseDTO chapterDetails,
                        ServletWebRequest request) {
                log.info("PUT /api/v1/chapter/{}", id);
                ChapterResponseDTO updatedChapter = chapterService.updateChapter(id, chapterDetails);
                return ResponseEntity
                                .ok(ApiResponse.success(updatedChapter, request.getRequest().getRequestURI()));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<ApiResponse<Void>> deleteChapter(
                        @Parameter(description = "Chapter ID", required = true) @PathVariable String id,
                        ServletWebRequest request) {
                log.info("DELETE /api/v1/chapter/{}", id);
                chapterService.deleteChapter(id);
                return ResponseEntity
                                .status(HttpStatus.NO_CONTENT)
                                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
        }

        @PatchMapping("/{id}/publish")
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> publishChapter(
                        @Parameter(description = "Chapter ID", required = true) @PathVariable String id,
                        ServletWebRequest request) {
                log.info("PATCH /api/v1/chapter/{}/publish", id);
                ChapterResponseDTO chapter = chapterService.publishChapter(id);
                return ResponseEntity
                                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
        }

        @PostMapping("/{id}/approve")
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> approveChapter(
                        @Parameter(description = "Chapter ID", required = true) @PathVariable String id,
                        ServletWebRequest request) {
                log.info("POST /api/v1/chapter/{}/approve", id);
                ChapterResponseDTO chapter = chapterService.approveChapter(id);
                return ResponseEntity
                                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
        }

        @PostMapping("/{id}/disapprove")
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> rejectChapter(
                        @Parameter(description = "Chapter ID", required = true) @PathVariable String id,
                        ServletWebRequest request) {
                log.info("POST /api/v1/chapter/{}/reject", id);
                ChapterResponseDTO chapter = chapterService.disapproveChapter(id);
                return ResponseEntity
                                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
        }

        @PatchMapping("/{accountId}/view")
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> incrementViewCount(
                        @Parameter(description = "Account ID", required = true) @PathVariable(name = "accountId", required = true) String accountId,
                        @Parameter(description = "Novel ID", required = true) @RequestParam(name = "novelId", required = true) String novelId,
                        @Parameter(description = "Chapter ID", required = true) @RequestParam(name = "chapterId", required = true) String chapterId,
                        ServletWebRequest request) {
                log.info("PATCH /api/v1/chapter/{}/view?novelId={}&chapterId={}", accountId, novelId, chapterId);
                ChapterResponseDTO chapter = chapterService.incrementViewCount(accountId, novelId, chapterId);
                return ResponseEntity
                                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
        }

        @GetMapping("/novel/{novelId}/status/{status}")
        public ResponseEntity<ApiResponse<List<ChapterResponseDTO>>> getChaptersByStatus(
                        @Parameter(description = "Novel ID", required = true) @PathVariable String novelId,
                        @Parameter(description = "Chapter status", required = true) @PathVariable String status,
                        ServletWebRequest request) {
                log.info("GET /api/v1/chapter/novel/{}/status/{}", novelId, status);
                List<ChapterResponseDTO> chapters = chapterService.getChaptersByStatus(novelId, status);
                return ResponseEntity
                                .ok(ApiResponse.success(chapters, request.getRequest().getRequestURI()));
        }

        @PatchMapping("/{id}/premium/{isPremium}")
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> togglePremiumStatus(
                        @Parameter(description = "Chapter ID", required = true) @PathVariable String id,
                        @Parameter(description = "Premium status flag", required = true) @PathVariable boolean isPremium,
                        ServletWebRequest request) {
                log.info("PATCH /api/v1/chapter/{}/premium/{}", id, isPremium);
                ChapterResponseDTO chapter = chapterService.togglePremiumStatus(id, isPremium);
                return ResponseEntity
                                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
        }

        @GetMapping("/search")
        public ResponseEntity<ApiResponse<List<ChapterResponseDTO>>> searchChaptersByTitle(
                        @Parameter(description = "Search query", required = true) @RequestParam String query,
                        ServletWebRequest request) {
                log.info("GET /api/v1/chapter/search?query={}", query);
                List<ChapterResponseDTO> chapters = chapterService.searchChaptersByTitle(query);
                return ResponseEntity
                                .ok(ApiResponse.success(chapters, request.getRequest().getRequestURI()));
        }

        @GetMapping("/popular")
        public ResponseEntity<ApiResponse<List<ChapterResponseDTO>>> getPopularChapters(
                        @Parameter(description = "Limit number of results", required = false) @RequestParam(defaultValue = "10") int limit,
                        ServletWebRequest request) {
                log.info("GET /api/v1/chapter/popular?limit={}", limit);
                List<ChapterResponseDTO> chapters = chapterService.getPopularChapters(limit);
                return ResponseEntity
                                .ok(ApiResponse.success(chapters, request.getRequest().getRequestURI()));
        }

        @PutMapping("/novel/{novelId}/reorder")
        public ResponseEntity<ApiResponse<Void>> updateChaptersOrder(
                        @Parameter(description = "Novel ID", required = true) @PathVariable String novelId,
                        @Parameter(description = "Ordered list of chapter IDs", required = true) @RequestBody List<String> chapterIds,
                        ServletWebRequest request) {
                log.info("PUT /api/v1/chapter/novel/{}/reorder", novelId);
                chapterService.updateChaptersOrder(chapterIds);
                return ResponseEntity
                                .status(HttpStatus.NO_CONTENT)
                                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
        }

        @GetMapping("/novel/{novelId}/first")
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> getFirstChapter(
                        @Parameter(description = "Novel ID", required = true) @PathVariable String novelId,
                        ServletWebRequest request) {
                log.info("GET /api/v1/chapter/novel/{}/first", novelId);
                ChapterResponseDTO chapter = chapterService.getFirstChapter(novelId);
                return ResponseEntity
                                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
        }

        @GetMapping("/novel/{novelId}/last")
        public ResponseEntity<ApiResponse<ChapterResponseDTO>> getLastChapter(
                        @Parameter(description = "Novel ID", required = true) @PathVariable String novelId,
                        ServletWebRequest request) {
                log.info("GET /api/v1/chapter/novel/{}/last", novelId);
                ChapterResponseDTO chapter = chapterService.getLastChapter(novelId);
                return ResponseEntity
                                .ok(ApiResponse.success(chapter, request.getRequest().getRequestURI()));
        }
}