package com.content.content_service.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.content.content_service.dtos.ChapterDTO.ChapterBaseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterCreateDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterResponseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterSummaryDTO;
import com.content.content_service.responses.ApiResponse;
import com.content.content_service.services.ChapterService;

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
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ChapterResponseDTO> createChapter(@Valid @RequestBody ChapterCreateDTO chapter) {
        ChapterResponseDTO createdChapter = chapterService.createChapter(chapter);
        return ApiResponse.created(createdChapter, "/api/v1/chapter");
    }

    @GetMapping("/{id}")
    public ApiResponse<ChapterResponseDTO> getChapterById(@PathVariable String id) {
        ChapterResponseDTO chapter = chapterService.getChapterById(id);
        return ApiResponse.success(chapter, "/api/v1/chapter/" + id);
    }

    @GetMapping("/novel/{novelId}")
    public ApiResponse<List<ChapterSummaryDTO>> getAllChaptersByStoryId(@PathVariable String novelId) {
        List<ChapterSummaryDTO> chapters = chapterService.getChaptersByNovelId(novelId);
        return ApiResponse.success(chapters, "/api/v1/chapter/novel/" + novelId);
    }

    @PutMapping("/{id}")
    public ApiResponse<ChapterResponseDTO> updateChapter(
            @PathVariable String id,
            @Valid @RequestBody ChapterBaseDTO chapterDetails) {
        ChapterResponseDTO updatedChapter = chapterService.updateChapter(id, chapterDetails);
        return ApiResponse.success(updatedChapter, "/api/v1/chapter/" + id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ApiResponse<Void> deleteChapter(@PathVariable String id) {
        chapterService.deleteChapter(id);
        return ApiResponse.<Void>success(null, "/api/v1/chapter/" + id);
    }

    @PatchMapping("/{id}/publish")
    public ApiResponse<ChapterResponseDTO> publishChapter(@PathVariable String id) {
        ChapterResponseDTO chapter = chapterService.publishChapter(id);
        return ApiResponse.success(chapter, "/api/v1/chapter/" + id + "/publish");
    }

    @PatchMapping("/{id}/view")
    public ApiResponse<ChapterResponseDTO> incrementViewCount(@PathVariable String id) {
        ChapterResponseDTO chapter = chapterService.incrementViewCount(id);
        return ApiResponse.success(chapter, "/api/v1/chapter/" + id + "/view");
    }

    @GetMapping("/novel/{novelId}/status/{status}")
    public ApiResponse<List<ChapterResponseDTO>> getChaptersByStatus(
            @PathVariable String novelId,
            @PathVariable String status) {
        List<ChapterResponseDTO> chapters = chapterService.getChaptersByStatus(novelId, status);
        return ApiResponse.success(chapters, "/api/v1/chapter/novel/" + novelId + "/status/" + status);
    }

    @PatchMapping("/{id}/premium/{isPremium}")
    public ApiResponse<ChapterResponseDTO> togglePremiumStatus(
            @PathVariable String id,
            @PathVariable boolean isPremium) {
        ChapterResponseDTO chapter = chapterService.togglePremiumStatus(id, isPremium);
        return ApiResponse.success(chapter, "/api/v1/chapter/" + id + "/premium/" + isPremium);
    }

    @GetMapping("/search")
    public ApiResponse<List<ChapterResponseDTO>> searchChaptersByTitle(@RequestParam String query) {
        List<ChapterResponseDTO> chapters = chapterService.searchChaptersByTitle(query);
        return ApiResponse.success(chapters, "/api/v1/chapter/search?query=" + query);
    }

    @GetMapping("/popular")
    public ApiResponse<List<ChapterResponseDTO>> getPopularChapters(
            @RequestParam(defaultValue = "10") int limit) {
        List<ChapterResponseDTO> chapters = chapterService.getPopularChapters(limit);
        return ApiResponse.success(chapters, "/api/v1/chapter/popular?limit=" + limit);
    }

    @PutMapping("/novel/{novelId}/reorder")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ApiResponse<Void> updateChaptersOrder(
            @PathVariable String novelId,
            @RequestBody List<String> chapterIds) {
        chapterService.updateChaptersOrder(chapterIds);
        return ApiResponse.<Void>success(null, "/api/v1/chapter/novel/" + novelId + "/reorder");
    }

    @GetMapping("/novel/{novelId}/first")
    public ApiResponse<ChapterResponseDTO> getFirstChapter(@PathVariable String novelId) {
        ChapterResponseDTO chapter = chapterService.getFirstChapter(novelId);
        return ApiResponse.success(chapter, "/api/v1/chapter/novel/" + novelId + "/first");
    }

    @GetMapping("/novel/{novelId}/last")
    public ApiResponse<ChapterResponseDTO> getLastChapter(@PathVariable String novelId) {
        ChapterResponseDTO chapter = chapterService.getLastChapter(novelId);
        return ApiResponse.success(chapter, "/api/v1/chapter/novel/" + novelId + "/last");
    }
}