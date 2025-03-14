<<<<<<< HEAD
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

@RestController
@RequestMapping("/api/v1/novel")
@RequiredArgsConstructor
public class NovelController {
    private final NovelService novelService;

    // CRUD operations
    @PostMapping
    public ResponseEntity<NovelResponseDTO> createNovel(@Valid @RequestBody NovelCreateDTO novel) {
        NovelResponseDTO created = novelService.createNovel(novel);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NovelEntity> getNovel(@PathVariable String id) {
        NovelEntity novel = novelService.getNovelById(id);
        return novel != null ? ResponseEntity.ok(novel) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<NovelResponseDTO> updateNovel(@PathVariable String id, @RequestBody NovelBaseDTO novel) {
        NovelResponseDTO updated = novelService.updateNovel(id, novel);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNovel(@PathVariable String id) {
        boolean deleted = novelService.deleteNovel(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    // Search and discovery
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

    // Trending and popularity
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

    // Top novels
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

    // Admin endpoints
    @DeleteMapping("/admin/all")
    public ResponseEntity<Void> deleteAllNovels() {
        novelService.deleteAllNovels();
        return ResponseEntity.noContent().build();
    }
}
=======
package com.content.content_service.controllers;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;

import com.content.content_service.dtos.NovelDTO.NovelBaseDTO;
import com.content.content_service.dtos.NovelDTO.NovelCreateDTO;
import com.content.content_service.dtos.NovelDTO.NovelResponseDTO;
import com.content.content_service.responses.ApiResponse;
import com.content.content_service.services.NovelService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/novel")
@RequiredArgsConstructor
@Tag(name = "Novel", description = "Novel management endpoints")
public class NovelController {
    private final NovelService novelService;

    // User endpoints
    @GetMapping("/paginated")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getPaginatedNovels(
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 20) Pageable pageable,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/paginated");
        Page<NovelResponseDTO> novels = novelService.getNovelsPaginated(pageable);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<NovelResponseDTO>>> searchNovels(
            @Parameter(description = "Search keyword", required = true)
            @RequestParam String keyword,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/search?keyword={}", keyword);
        List<NovelResponseDTO> novels = novelService.searchNovels(keyword);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/genre/{genreName}")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getNovelsByGenre(
            @Parameter(description = "Genre name", required = true)
            @PathVariable String genreName,
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 20) Pageable pageable,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/genre/{}", genreName);
        Page<NovelResponseDTO> novels = novelService.getNovelsByGenrePaginated(genreName, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getNovelsByAuthor(
            @Parameter(description = "Author ID", required = true)
            @PathVariable String authorId,
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 20) Pageable pageable,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/author/{}", authorId);
        Page<NovelResponseDTO> novels = novelService.getNovelsByAuthor(authorId, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/trending")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getTrendingNovels(
            @Parameter(description = "Pagination parameters")
            @PageableDefault(size = 20) Pageable pageable,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/trending");
        Page<NovelResponseDTO> novels = novelService.getTrendingNovels(pageable);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getRecentUpdates(
            @Parameter(description = "Maximum number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/recent?limit={}", limit);
        Page<NovelResponseDTO> novels = novelService.getRecentUpdates(limit);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/hot/daily")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getHotNovelsByDay(
            @Parameter(description = "Maximum number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/hot/daily?limit={}", limit);
        Page<NovelResponseDTO> novels = novelService.getHotNovelsByDay(limit);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/hot/weekly")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getHotNovelsByWeek(
            @Parameter(description = "Maximum number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/hot/weekly?limit={}", limit);
        Page<NovelResponseDTO> novels = novelService.getHotNovelsByWeek(limit);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/hot/yearly")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getHotNovelsByYear(
            @Parameter(description = "Maximum number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/hot/yearly?limit={}", limit);
        Page<NovelResponseDTO> novels = novelService.getHotNovelsByYear(limit);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/top/rating")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getTopNovelsByRating(
            @Parameter(description = "Maximum number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/top/rating?limit={}", limit);
        Page<NovelResponseDTO> novels = novelService.getTopNovelsByRating(limit);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/top/likes")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getTopNovelsByLikes(
            @Parameter(description = "Maximum number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/top/likes?limit={}", limit);
        Page<NovelResponseDTO> novels = novelService.getTopNovelsByLikes(limit);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/top/views")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getTopNovelsByViews(
            @Parameter(description = "Maximum number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/top/views?limit={}", limit);
        Page<NovelResponseDTO> novels = novelService.getTopNovelsByViews(limit);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @GetMapping("/top/upvotes")
    public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getTopNovelsByUpvotes(
            @Parameter(description = "Maximum number of results", required = false)
            @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/top/upvotes?limit={}", limit);
        Page<NovelResponseDTO> novels = novelService.getTopNovelsByUpvotes(limit);
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    // User interaction
    @PatchMapping("/{id}/view")
    public ResponseEntity<ApiResponse<NovelResponseDTO>> incrementViewCount(
            @Parameter(description = "Novel ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("PATCH /api/v1/novel/{}/view", id);
        NovelResponseDTO novel = novelService.incrementViewCount(id);
        return ResponseEntity
                .ok(ApiResponse.success(novel, request.getRequest().getRequestURI()));
    }

    // Author endpoints
    @PostMapping
    public ResponseEntity<ApiResponse<NovelResponseDTO>> createNovel(
            @Parameter(description = "Novel details to create", required = true, schema = @Schema(implementation = NovelCreateDTO.class))
            @Valid @RequestBody NovelCreateDTO novel,
            ServletWebRequest request) {
        log.info("POST /api/v1/novel {}", novel);
        NovelResponseDTO created = novelService.createNovel(novel);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(created, request.getRequest().getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NovelResponseDTO>> getNovel(
            @Parameter(description = "Novel ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("GET /api/v1/novel/{}", id);
        NovelResponseDTO novel = novelService.getNovelById(id);
        return ResponseEntity
                .ok(ApiResponse.success(novel, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<NovelResponseDTO>> updateNovel(
            @Parameter(description = "Novel ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Updated novel details", required = true, schema = @Schema(implementation = NovelBaseDTO.class))
            @Valid @RequestBody NovelBaseDTO novel,
            ServletWebRequest request) {
        log.info("PATCH /api/v1/novel/{}", id);
        NovelResponseDTO updated = novelService.updateNovel(id, novel);
        return ResponseEntity
                .ok(ApiResponse.success(updated, request.getRequest().getRequestURI()));
    }

    // Author and Admin endpoints
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNovel(
            @Parameter(description = "Novel ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("DELETE /api/v1/novel/{}", id);
        novelService.deleteNovel(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
    }

    // Admin endpoints
    @GetMapping
    public ResponseEntity<ApiResponse<List<NovelResponseDTO>>> getAllNovels(ServletWebRequest request) {
        log.info("GET /api/v1/novel");
        List<NovelResponseDTO> novels = novelService.getAllNovels();
        return ResponseEntity
                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
    }

    @DeleteMapping("/admin/all")
    public ResponseEntity<ApiResponse<Void>> deleteAllNovels(ServletWebRequest request) {
        log.info("DELETE /api/v1/novel/admin/all");
        novelService.deleteAllNovels();
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
    }
}
>>>>>>> feat/be/VERSE-4
