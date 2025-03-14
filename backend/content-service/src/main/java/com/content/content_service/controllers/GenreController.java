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

import com.content.content_service.models.GenreEntity;
import com.content.content_service.services.GenreService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/genre")
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;

    @PostMapping
    public ResponseEntity<GenreEntity> createGenre(@RequestBody GenreEntity genre) {
        GenreEntity createdGenre = genreService.createGenre(genre);
        if (createdGenre == null) {
            return ResponseEntity.badRequest().build();
        }
        return new ResponseEntity<>(createdGenre, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GenreEntity> getGenreById(@PathVariable String id) {
        GenreEntity genre = genreService.getGenreById(new ObjectId(id));
        if (genre == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(genre);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<GenreEntity> getGenreByName(@PathVariable String name) {
        return genreService.getGenreByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<GenreEntity> getGenreBySlug(@PathVariable String slug) {
        return genreService.getGenreBySlug(slug)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<GenreEntity>> getAllGenres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        return ResponseEntity.ok(genreService.getAllGenres(pageable));
    }

    @GetMapping("/active")
    public ResponseEntity<Page<GenreEntity>> getActiveGenres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        return ResponseEntity.ok(genreService.getActiveGenres(pageable));
    }

    @GetMapping("/all")
    public ResponseEntity<List<GenreEntity>> getAllGenresList() {
        return ResponseEntity.ok(genreService.getAllGenres());
    }

    @GetMapping("/active/list")
    public ResponseEntity<List<GenreEntity>> getActiveGenresList() {
        return ResponseEntity.ok(genreService.getActiveGenres());
    }

    @PutMapping("/{id}")
    public ResponseEntity<GenreEntity> updateGenre(
            @PathVariable String id,
            @RequestBody GenreEntity genreDetails) {

        GenreEntity updatedGenre = genreService.updateGenre(new ObjectId(id), genreDetails);
        if (updatedGenre == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedGenre);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGenre(@PathVariable String id) {
        genreService.deleteGenre(new ObjectId(id));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status/{isActive}")
    public ResponseEntity<GenreEntity> toggleGenreStatus(
            @PathVariable String id,
            @PathVariable boolean isActive) {

        GenreEntity genre = genreService.toggleGenreStatus(new ObjectId(id), isActive);
        if (genre == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(genre);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<GenreEntity>> searchGenresByName(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(genreService.searchGenresByName(query, pageable));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<GenreEntity>> createGenresFromNames(@RequestBody List<String> genreNames) {
        return new ResponseEntity<>(genreService.createGenresFromNames(genreNames), HttpStatus.CREATED);
    }
}
=======
package com.content.content_service.controllers;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;

import com.content.content_service.dtos.GenreDTO.GenreBaseDTO;
import com.content.content_service.dtos.GenreDTO.GenreCreateDTO;
import com.content.content_service.dtos.GenreDTO.GenreResponseDTO;
import com.content.content_service.responses.ApiResponse;
import com.content.content_service.services.GenreService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/genre")
@RequiredArgsConstructor
@Tag(name = "Genre", description = "Genre management endpoints")
public class GenreController {

    private final GenreService genreService;

    @PostMapping
    public ResponseEntity<ApiResponse<GenreResponseDTO>> createGenre(
            @Parameter(description = "Genre details to create", required = true, schema = @Schema(implementation = GenreCreateDTO.class))
            @Valid @RequestBody GenreCreateDTO genre,
            ServletWebRequest request) {
        log.info("POST /api/v1/genre {}", genre);
        GenreResponseDTO createdGenre = genreService.createGenre(genre);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(createdGenre, request.getRequest().getRequestURI()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GenreResponseDTO>> getGenreById(
            @Parameter(description = "Genre ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        log.info("GET /api/v1/genre/{}", id);
        GenreResponseDTO genre = genreService.getGenreById(id);
        return ResponseEntity
                .ok(ApiResponse.success(genre, request.getRequest().getRequestURI()));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<ApiResponse<GenreResponseDTO>> getGenreByName(
            @Parameter(description = "Genre name", required = true)
            @PathVariable String name,
            ServletWebRequest request) {
        log.info("GET /api/v1/genre/name/{}", name);
        GenreResponseDTO genre = genreService.getGenreByName(name);
        return ResponseEntity
                .ok(ApiResponse.success(genre, request.getRequest().getRequestURI()));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<GenreResponseDTO>> getGenreBySlug(
            @Parameter(description = "Genre slug", required = true)
            @PathVariable String slug,
            ServletWebRequest request) {
        log.info("GET /api/v1/genre/slug/{}", slug);
        GenreResponseDTO genre = genreService.getGenreBySlug(slug);
        return ResponseEntity
                .ok(ApiResponse.success(genre, request.getRequest().getRequestURI()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<GenreResponseDTO>>> getAllGenres(
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field", required = false)
            @RequestParam(defaultValue = "name") String sort,
            @Parameter(description = "Sort direction", required = false)
            @RequestParam(defaultValue = "asc") String direction,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/genre?page={}&size={}&sort={}&direction={}", page, size, sort, direction);
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<GenreResponseDTO> genres = genreService.getAllGenres(pageable);
        return ResponseEntity
                .ok(ApiResponse.success(genres, request.getRequest().getRequestURI()));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<Page<GenreResponseDTO>>> getActiveGenres(
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field", required = false)
            @RequestParam(defaultValue = "name") String sort,
            @Parameter(description = "Sort direction", required = false)
            @RequestParam(defaultValue = "asc") String direction,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/genre/active?page={}&size={}&sort={}&direction={}", page, size, sort, direction);
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<GenreResponseDTO> genres = genreService.getActiveGenres(pageable);
        return ResponseEntity
                .ok(ApiResponse.success(genres, request.getRequest().getRequestURI()));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<GenreResponseDTO>>> getAllGenresList(ServletWebRequest request) {
        log.info("GET /api/v1/genre/all");
        List<GenreResponseDTO> genres = genreService.getAllGenres();
        return ResponseEntity
                .ok(ApiResponse.success(genres, request.getRequest().getRequestURI()));
    }

    @GetMapping("/active/list")
    public ResponseEntity<ApiResponse<List<GenreResponseDTO>>> getActiveGenresList(ServletWebRequest request) {
        log.info("GET /api/v1/genre/active/list");
        List<GenreResponseDTO> genres = genreService.getActiveGenres();
        return ResponseEntity
                .ok(ApiResponse.success(genres, request.getRequest().getRequestURI()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GenreResponseDTO>> updateGenre(
            @Parameter(description = "Genre ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Updated genre details", required = true, schema = @Schema(implementation = GenreBaseDTO.class))
            @Valid @RequestBody GenreBaseDTO genreDetails,
            ServletWebRequest request) {
        
        log.info("PUT /api/v1/genre/{}", id);
        GenreResponseDTO updatedGenre = genreService.updateGenre(id, genreDetails);
        return ResponseEntity
                .ok(ApiResponse.success(updatedGenre, request.getRequest().getRequestURI()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGenre(
            @Parameter(description = "Genre ID", required = true)
            @PathVariable String id,
            ServletWebRequest request) {
        
        log.info("DELETE /api/v1/genre/{}", id);
        genreService.deleteGenre(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.<Void>success(null, request.getRequest().getRequestURI()));
    }

    @PatchMapping("/{id}/status/{isActive}")
    public ResponseEntity<ApiResponse<GenreResponseDTO>> toggleGenreStatus(
            @Parameter(description = "Genre ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Active status flag", required = true)
            @PathVariable boolean isActive,
            ServletWebRequest request) {
        
        log.info("PATCH /api/v1/genre/{}/status/{}", id, isActive);
        GenreResponseDTO genre = genreService.toggleGenreStatus(id, isActive);
        return ResponseEntity
                .ok(ApiResponse.success(genre, request.getRequest().getRequestURI()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<GenreResponseDTO>>> searchGenresByName(
            @Parameter(description = "Search query", required = true)
            @RequestParam String query,
            @Parameter(description = "Page number", required = false)
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size", required = false)
            @RequestParam(defaultValue = "20") int size,
            ServletWebRequest request) {
        
        log.info("GET /api/v1/genre/search?query={}&page={}&size={}", query, page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<GenreResponseDTO> genres = genreService.searchGenresByName(query, pageable);
        return ResponseEntity
                .ok(ApiResponse.success(genres, request.getRequest().getRequestURI()));
    }

    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<List<GenreResponseDTO>>> createGenresFromNames(
            @Parameter(description = "List of genre names", required = true)
            @RequestBody List<String> genreNames,
            ServletWebRequest request) {
        
        log.info("POST /api/v1/genre/batch with {} genre names", genreNames.size());
        List<GenreResponseDTO> createdGenres = genreService.createGenresFromNames(genreNames);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(createdGenres, request.getRequest().getRequestURI()));
    }
}
>>>>>>> feat/be/VERSE-4
