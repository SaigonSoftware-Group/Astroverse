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
