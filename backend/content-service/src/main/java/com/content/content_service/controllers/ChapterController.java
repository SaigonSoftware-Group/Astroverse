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
}