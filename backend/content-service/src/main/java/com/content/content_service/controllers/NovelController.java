package com.content.content_service.controllers;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.multipart.MultipartFile;

import com.content.content_service.dtos.NovelDTO.NovelBaseDTO;
import com.content.content_service.dtos.NovelDTO.NovelChapterTimeDTO;
import com.content.content_service.dtos.NovelDTO.NovelCreateDTO;
import com.content.content_service.dtos.NovelDTO.NovelResponseDTO;
import com.content.content_service.responses.ApiResponse;
import com.content.content_service.services.NovelService;
import com.content.content_service.services.MongoImageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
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

        private final MongoImageService mongoImageService;

        @GetMapping("/search")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> searchNovels(
                        @Parameter(description = "Search keyword", required = true) @RequestParam String keyword,
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/search?keyword={}", keyword);
                Page<NovelResponseDTO> novels = novelService.searchNovels(keyword, pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        // @GetMapping("/genre/{genreId}")
        // public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getNovelsByGenre(
        // @Parameter(description = "Genre Id", required = true)
        // @PathVariable String genreId,
        // @Parameter(description = "Pagination parameters")
        // @PageableDefault(size = 20) Pageable pageable,
        // ServletWebRequest request) {
        // log.info("GET /api/v1/novel/genre/{}", genreId);
        // Page<NovelResponseDTO> novels =
        // novelService.getNovelsByGenrePaginated(genreId, pageable);
        // return ResponseEntity
        // .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        // }


        // User endpoints
        @GetMapping("/paginated")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getPaginatedNovels(
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/paginated");
                Page<NovelResponseDTO> novels = novelService.getNovelsPaginated(pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/approved")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getApprovedNovels(
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/approved");
                Page<NovelResponseDTO> novels = novelService.getApprovedNovelsPaginated(pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/genre/{genreName}")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getNovelsByGenre(
                        @Parameter(description = "Genre name", required = true) @PathVariable String genreName,
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/genre/{}", genreName);
                Page<NovelResponseDTO> novels = novelService.getNovelsByGenrePaginated(genreName, pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/author/{authorId}")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getNovelsByAuthor(
                        @Parameter(description = "Author ID", required = true) @PathVariable String authorId,
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/author/{}", authorId);
                Page<NovelResponseDTO> novels = novelService.getNovelsByAuthor(authorId, pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/trending")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getTrendingNovels(
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/trending");
                Page<NovelResponseDTO> novels = novelService.getTrendingNovels(pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/recent")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getRecentUpdates(
                        @Parameter(description = "Maximum number of results", required = false) @RequestParam(defaultValue = "10") int limit,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/recent?limit={}", limit);
                Page<NovelResponseDTO> novels = novelService.getRecentUpdates(limit);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/hot/daily")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getHotNovelsByDay(
                        @Parameter(description = "Maximum number of results", required = false) @RequestParam(defaultValue = "10") int limit,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/hot/daily?limit={}", limit);
                Page<NovelResponseDTO> novels = novelService.getHotNovelsByDay(limit);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/hot/weekly")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getHotNovelsByWeek(
                        @Parameter(description = "Maximum number of results", required = false) @RequestParam(defaultValue = "10") int limit,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/hot/weekly?limit={}", limit);
                Page<NovelResponseDTO> novels = novelService.getHotNovelsByWeek(limit);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/hot/yearly")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getHotNovelsByYear(
                        @Parameter(description = "Maximum number of results", required = false) @RequestParam(defaultValue = "10") int limit,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/hot/yearly?limit={}", limit);
                Page<NovelResponseDTO> novels = novelService.getHotNovelsByYear(limit);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/top/likeList")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getPaginatedTopNovelsByLikes(
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/top/likeList");
                Page<NovelResponseDTO> novels = novelService.getNovelsPaginatedByLikes(pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/top/likes")
        public ResponseEntity<ApiResponse<List<NovelResponseDTO>>> getTopNovelsByLikes(
                        @Parameter(description = "Maximum number of results", required = false) @RequestParam(defaultValue = "10") int limit,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/top/likes?limit={}", limit);
                List<NovelResponseDTO> novels = novelService.getTopNovelsByLikes(limit);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/top/viewList")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getPaginatedTopNovelsByViews(
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/top/viewList");
                Page<NovelResponseDTO> novels = novelService.getNovelsPaginatedByViews(pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/top/views")
        public ResponseEntity<ApiResponse<List<NovelResponseDTO>>> getTopNovelsByViews(
                        @Parameter(description = "Maximum number of results", required = false) @RequestParam(defaultValue = "10") int limit,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/top/views?limit={}", limit);
                List<NovelResponseDTO> novels = novelService.getTopNovelsByViews(limit);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/top/upvoteList")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getPaginatedTopNovelsByUpVotes(
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/top/upvoteList");
                Page<NovelResponseDTO> novels = novelService.getNovelsPaginatedByUpVotes(pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/top/upvotes")
        public ResponseEntity<ApiResponse<List<NovelResponseDTO>>> getTopNovelsByUpvotes(
                        @Parameter(description = "Maximum number of results", required = false) @RequestParam(defaultValue = "10") int limit,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/top/upvotes?limit={}", limit);
                List<NovelResponseDTO> novels = novelService.getTopNovelsByUpvotes(limit);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/top/followList")
        public ResponseEntity<ApiResponse<Page<NovelResponseDTO>>> getPaginatedTopNovelsByFollows(
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/top/upvoteList");
                Page<NovelResponseDTO> novels = novelService.getNovelsPaginatedByUpVotes(pageable);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        @GetMapping("/top/follows")
        public ResponseEntity<ApiResponse<List<NovelResponseDTO>>> getTopNovelsByFollow(
                        @Parameter(description = "Maximum number of results", required = false) @RequestParam(defaultValue = "10") int limit,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/top/follows?limit={}", limit);
                List<NovelResponseDTO> novels = novelService.getTopNovelsByFollows(limit);
                return ResponseEntity
                                .ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }

        // User interaction
        // @PatchMapping("/{id}/view")
        // public ResponseEntity<ApiResponse<NovelResponseDTO>> incrementViewCount(
        // @Parameter(description = "Novel ID", required = true)
        // @PathVariable String id,
        // ServletWebRequest request) {
        // log.info("PATCH /api/v1/novel/{}/view", id);
        // NovelResponseDTO novel = novelService.incrementViewCount(id);
        // return ResponseEntity
        // .ok(ApiResponse.success(novel, request.getRequest().getRequestURI()));
        // }


        // User interaction
        @PatchMapping("/{id}/view")
        public ResponseEntity<ApiResponse<NovelResponseDTO>> incrementViewCount(
                        @Parameter(description = "Novel ID", required = true) @PathVariable String id,
                        ServletWebRequest request) {
                log.info("PATCH /api/v1/novel/{}/view", id);
                NovelResponseDTO novel = novelService.incrementViewCount(id);
                return ResponseEntity
                                .ok(ApiResponse.success(novel, request.getRequest().getRequestURI()));
        }

        // Author endpoints
        @PostMapping
        public ResponseEntity<ApiResponse<NovelResponseDTO>> createNovel(
                        @Parameter(description = "Novel details to create", required = true, schema = @Schema(implementation = NovelCreateDTO.class)) @Valid @RequestBody NovelCreateDTO novel,
                        ServletWebRequest request) {
                log.info("POST /api/v1/novel {}", novel);
                NovelResponseDTO created = novelService.createNovel(novel);
                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(ApiResponse.created(created, request.getRequest().getRequestURI()));
        }

        @GetMapping("/{id}")
        public ResponseEntity<ApiResponse<NovelResponseDTO>> getNovel(
                        @Parameter(description = "Novel ID", required = true) @PathVariable String id,
                        ServletWebRequest request) {
                log.info("GET /api/v1/novel/{}", id);
                NovelResponseDTO novel = novelService.getNovelById(id);
                return ResponseEntity
                                .ok(ApiResponse.success(novel, request.getRequest().getRequestURI()));
        }

        @PatchMapping("/{id}")
        public ResponseEntity<ApiResponse<NovelResponseDTO>> updateNovel(
                        @Parameter(description = "Novel ID", required = true) @PathVariable String id,
                        @Parameter(description = "Updated novel details", required = true, schema = @Schema(implementation = NovelBaseDTO.class)) @Valid @RequestBody NovelBaseDTO novel,
                        ServletWebRequest request) {
                log.info("PATCH /api/v1/novel/{}", id);
                NovelResponseDTO updated = novelService.updateNovel(id, novel);
                return ResponseEntity
                                .ok(ApiResponse.success(updated, request.getRequest().getRequestURI()));
        }

        @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        @Operation(summary = "Upload image to MongoDB GridFS", description = "Upload image file to MongoDB GridFS storage")
        public ResponseEntity<ApiResponse<String>> upload(
                        @Parameter(description = "Image file to upload (max 5MB, jpeg/png/gif/webp)", required = true)
                        @RequestPart(name = "file", required = true) MultipartFile file,
                        ServletWebRequest request) throws IOException {

                log.info("POST /api/v1/novel/upload - Uploading to MongoDB GridFS");
                
                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(mongoImageService.uploadFile(file),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/image/{fileId}")
        @Operation(summary = "Get image from MongoDB GridFS", description = "Retrieve image file from MongoDB GridFS by file ID")
        public ResponseEntity<byte[]> getImage(
                        @Parameter(description = "File ID in MongoDB GridFS", required = true)
                        @PathVariable String fileId) throws IOException {
                
                try {
                        log.info("GET /api/v1/novel/image/{}", fileId);
                        
                        InputStream inputStream = mongoImageService.getFileContent(fileId);
                        
                        byte[] imageBytes = inputStream.readAllBytes();
                        inputStream.close();
                        
                        HttpHeaders headers = new HttpHeaders();
                        String contentType = mongoImageService.getFileContentType(fileId);
                        headers.setContentType(MediaType.parseMediaType(contentType));
                        headers.setCacheControl("max-age=31536000, public"); // Cache for 1 year
                        headers.set("X-Content-Type-Options", "nosniff");
                        
                        return ResponseEntity
                                        .ok()
                                        .headers(headers)
                                        .body(imageBytes);
                                        
                } catch (Exception e) {
                        log.error("Error retrieving image: {}", fileId, e);
                        return ResponseEntity.notFound().build();
                }
        }

        @DeleteMapping("/image/{fileId}")
        @Operation(summary = "Delete image from MongoDB GridFS", description = "Delete image file from MongoDB GridFS by file ID")
        public ResponseEntity<ApiResponse<Void>> deleteImage(
                        @Parameter(description = "File ID in MongoDB GridFS", required = true)
                        @PathVariable String fileId,
                        ServletWebRequest request) {
                
                try {
                        log.info("DELETE /api/v1/novel/image/{}", fileId);
                        mongoImageService.deleteFile(fileId);
                        return ResponseEntity
                                        .ok()
                                        .body(ApiResponse.success(null, request.getRequest().getRequestURI()));
                } catch (Exception e) {
                        log.error("Error deleting image: {}", fileId, e);
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                        .body(ApiResponse.<Void>error("Failed to delete image", request.getRequest().getRequestURI()));
                }
        }

        // Author and Admin endpoints
        @DeleteMapping("/{id}")
        public ResponseEntity<ApiResponse<Void>> deleteNovel(
                        @Parameter(description = "Novel ID", required = true) @PathVariable String id,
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

        @Operation(summary = "Get multiple novel details by their IDs", description = "Retrieves a list of novels based on the provided list of novel IDs.")
        @PostMapping("/by-ids")
        public ResponseEntity<ApiResponse<List<NovelResponseDTO>>> getNovelsByIds(
                        @Parameter(description = "List of objects containing novel IDs to fetch", required = true, content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = NovelChapterTimeDTO.class)))) @Valid @RequestBody List<NovelChapterTimeDTO> requestBody,
                        ServletWebRequest request) {

                log.info("POST /api/v1/novel/by-ids received request for {} novel IDs", requestBody.size());

                // Extract only the novel IDs from the request body
                List<String> novelIds = requestBody.stream()
                                .map(NovelChapterTimeDTO::getNovelId)
                                .filter(id -> id != null && !id.trim().isEmpty()) // Basic filtering
                                .distinct() // Ensure uniqueness
                                .collect(Collectors.toList());

                if (novelIds.isEmpty()) {
                        log.warn("POST /api/v1/novel/by-ids - No valid novel IDs provided in the request body.");
                        // Return empty list or bad request depending on requirements
                        return ResponseEntity.ok(ApiResponse.success(List.of(), request.getRequest().getRequestURI()));
                }

                List<NovelResponseDTO> novels = novelService.getNovelsByIds(novelIds);
                return ResponseEntity.ok(ApiResponse.success(novels,
                request.getRequest().getRequestURI()));

                // // Return the results directly from the service call
                // return ResponseEntity.ok(ApiResponse.success(novels, request.getRequest().getRequestURI()));
        }
        @GetMapping("/generateAllSlug")
        public ResponseEntity<ApiResponse<Void>> generateAllSlugs(ServletWebRequest request) {
                log.info("GET /api/v1/novel/generateAllSlug");
                novelService.generateAndSaveSlugsForAllNovels();
                return ResponseEntity
                                .status(HttpStatus.NO_CONTENT)
                                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
        }
}
