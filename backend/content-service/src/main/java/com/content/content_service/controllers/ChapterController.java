package com.content.content_service.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.content.content_service.dtos.ChapterDTO.ChapterBaseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterCreateDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterResponseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterSummaryDTO;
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
    public ResponseEntity<ChapterResponseDTO> createChapter(@Valid @RequestBody ChapterCreateDTO chapter) {
        return new ResponseEntity<>(chapterService.createChapter(chapter), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChapterResponseDTO> getChapterById(@PathVariable String id) {
        return ResponseEntity.ok(chapterService.getChapterById(id));
    }

    @GetMapping("/novel/{novelId}")
    public ResponseEntity<List<ChapterSummaryDTO>> getAllChaptersByStoryId(@PathVariable String novelId) {
        return ResponseEntity.ok(chapterService.getChaptersByNovelId(novelId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChapterResponseDTO> updateChapter(
            @PathVariable String id,
            @Valid @RequestBody ChapterBaseDTO chapterDetails) {
        return ResponseEntity.ok(chapterService.updateChapter(id, chapterDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChapter(@PathVariable String id) {
        chapterService.deleteChapter(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<ChapterResponseDTO> publishChapter(@PathVariable String id) {
        return ResponseEntity.ok(chapterService.publishChapter(id));
    }

    @PatchMapping("/{id}/view")
    public ResponseEntity<ChapterResponseDTO> incrementViewCount(@PathVariable String id) {
        return ResponseEntity.ok(chapterService.incrementViewCount(id));
    }

    @GetMapping("/novel/{novelId}/status/{status}")
    public ResponseEntity<List<ChapterResponseDTO>> getChaptersByStatus(
            @PathVariable String novelId,
            @PathVariable String status) {
        return ResponseEntity.ok(chapterService.getChaptersByStatus(novelId, status));
    }

    @PatchMapping("/{id}/premium/{isPremium}")
    public ResponseEntity<ChapterResponseDTO> togglePremiumStatus(
            @PathVariable String id,
            @PathVariable boolean isPremium) {
        return ResponseEntity.ok(chapterService.togglePremiumStatus(id, isPremium));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ChapterResponseDTO>> searchChaptersByTitle(@RequestParam String query) {
        return ResponseEntity.ok(chapterService.searchChaptersByTitle(query));
    }

    @GetMapping("/popular")
    public ResponseEntity<List<ChapterResponseDTO>> getPopularChapters(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(chapterService.getPopularChapters(limit));
    }

    @PutMapping("/novel/{novelId}/reorder")
    public ResponseEntity<Void> updateChaptersOrder(
            @PathVariable String novelId,
            @RequestBody List<String> chapterIds) {
        chapterService.updateChaptersOrder(chapterIds);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/novel/{novelId}/first")
    public ResponseEntity<ChapterResponseDTO> getFirstChapter(@PathVariable String novelId) {
        return ResponseEntity.ok(chapterService.getFirstChapter(novelId));
    }

    @GetMapping("/novel/{novelId}/last")
    public ResponseEntity<ChapterResponseDTO> getLastChapter(@PathVariable String novelId) {
        return ResponseEntity.ok(chapterService.getLastChapter(novelId));
    }
}