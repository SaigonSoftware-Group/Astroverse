package com.content.content_service.controllers;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.content.content_service.dtos.NovelDTO.NovelBaseDTO;
import com.content.content_service.dtos.NovelDTO.NovelCreateDTO;
import com.content.content_service.dtos.NovelDTO.NovelResponseDTO;
import com.content.content_service.models.NovelEntity;
import com.content.content_service.services.NovelService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/novel")
@RequiredArgsConstructor
public class NovelController {
    private final NovelService novelService;

    // User endpoints
    @GetMapping
    public ResponseEntity<List<NovelEntity>> getAllNovels() {
        return ResponseEntity.ok(novelService.getAllNovels());
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<NovelEntity>> getPaginatedNovels(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(novelService.getNovelsPaginated(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<List<NovelEntity>> searchNovels(@RequestParam String keyword) {
        return ResponseEntity.ok(novelService.searchNovels(keyword));
    }

    @GetMapping("/genre/{genreId}")
    public ResponseEntity<List<NovelEntity>> getNovelsByGenre(@PathVariable String genreId) {
        return ResponseEntity.ok(novelService.getNovelsByGenre(genreId));
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<NovelEntity>> getNovelsByAuthor(@PathVariable String authorId) {
        return ResponseEntity.ok(novelService.getNovelsByAuthor(authorId));
    }

    @GetMapping("/trending")
    public ResponseEntity<List<NovelEntity>> getTrendingNovels() {
        return ResponseEntity.ok(novelService.getTrendingNovels());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<NovelEntity>> getRecentUpdates(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(novelService.getRecentUpdates(limit));
    }

    @GetMapping("/hot/daily")
    public ResponseEntity<Page<NovelEntity>> getHotNovelsByDay(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(novelService.getHotNovelsByDay(limit));
    }

    @GetMapping("/hot/weekly")
    public ResponseEntity<Page<NovelEntity>> getHotNovelsByWeek(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(novelService.getHotNovelsByWeek(limit));
    }

    @GetMapping("/hot/yearly")
    public ResponseEntity<Page<NovelEntity>> getHotNovelsByYear(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(novelService.getHotNovelsByYear(limit));
    }

    @GetMapping("/top/rating")
    public ResponseEntity<Page<NovelEntity>> getTopNovelsByRating(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(novelService.getTopNovelsByRating(limit));
    }

    @GetMapping("/top/likes")
    public ResponseEntity<Page<NovelEntity>> getTopNovelsByLikes(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(novelService.getTopNovelsByLikes(limit));
    }

    @GetMapping("/top/views")
    public ResponseEntity<Page<NovelEntity>> getTopNovelsByViews(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(novelService.getTopNovelsByViews(limit));
    }

    @GetMapping("/top/upvotes")
    public ResponseEntity<Page<NovelEntity>> getTopNovelsByUpvotes(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(novelService.getTopNovelsByUpvotes(limit));
    }

    // User interaction
    @PostMapping("/{id}/view")
    public ResponseEntity<NovelEntity> incrementViewCount(@PathVariable String id) {
        NovelEntity novel = novelService.incrementViewCount(id);
        return novel != null ? ResponseEntity.ok(novel) : ResponseEntity.notFound().build();
    }

    // Author endpoints
    @PostMapping
    public ResponseEntity<NovelResponseDTO> createNovel(@Valid @RequestBody NovelCreateDTO novel) {
        log.info("Creating new novel: {}", novel);
        NovelResponseDTO created = novelService.createNovel(novel);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NovelResponseDTO> getNovel(@PathVariable String id) {
        NovelEntity novel = novelService.getNovelById(id);
        return novel != null ? ResponseEntity.ok(novelService.convertToResponseDTO(novel))
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<NovelResponseDTO> updateNovel(@PathVariable String id,
            @Valid @RequestBody NovelBaseDTO novel) {
        NovelResponseDTO updated = novelService.updateNovel(id, novel);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    // Author and Admin endpoints
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNovel(@PathVariable String id) {
        boolean deleted = novelService.deleteNovel(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // Admin endpoints
    @DeleteMapping("/admin/all")
    public ResponseEntity<Void> deleteAllNovels() {
        novelService.deleteAllNovels();
        return ResponseEntity.noContent().build();
    }
}
