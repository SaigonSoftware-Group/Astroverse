package com.content.content_service.controllers;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.content.content_service.dtos.GenreDTO.GenreBaseDTO;
import com.content.content_service.dtos.GenreDTO.GenreCreateDTO;
import com.content.content_service.dtos.GenreDTO.GenreResponseDTO;
import com.content.content_service.services.GenreService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/genre")
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;

    @PostMapping
    public ResponseEntity<GenreResponseDTO> createGenre(@Valid @RequestBody GenreCreateDTO genre) {
        return new ResponseEntity<>(genreService.createGenre(genre), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GenreResponseDTO> getGenreById(@PathVariable String id) {
        return ResponseEntity.ok(genreService.getGenreById(id));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<GenreResponseDTO> getGenreByName(@PathVariable String name) {
        return ResponseEntity.ok(genreService.getGenreByName(name));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<GenreResponseDTO> getGenreBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(genreService.getGenreBySlug(slug));
    }

    @GetMapping
    public ResponseEntity<Page<GenreResponseDTO>> getAllGenres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        return ResponseEntity.ok(genreService.getAllGenres(pageable));
    }

    @GetMapping("/active")
    public ResponseEntity<Page<GenreResponseDTO>> getActiveGenres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));

        return ResponseEntity.ok(genreService.getActiveGenres(pageable));
    }

    @GetMapping("/all")
    public ResponseEntity<List<GenreResponseDTO>> getAllGenresList() {
        return ResponseEntity.ok(genreService.getAllGenres());
    }

    @GetMapping("/active/list")
    public ResponseEntity<List<GenreResponseDTO>> getActiveGenresList() {
        return ResponseEntity.ok(genreService.getActiveGenres());
    }

    @PutMapping("/{id}")
    public ResponseEntity<GenreResponseDTO> updateGenre(
            @PathVariable String id,
            @Valid @RequestBody GenreBaseDTO genreDetails) {

        return ResponseEntity.ok(genreService.updateGenre(id, genreDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGenre(@PathVariable String id) {
        genreService.deleteGenre(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status/{isActive}")
    public ResponseEntity<GenreResponseDTO> toggleGenreStatus(
            @PathVariable String id,
            @PathVariable boolean isActive) {

        return ResponseEntity.ok(genreService.toggleGenreStatus(id, isActive));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<GenreResponseDTO>> searchGenresByName(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(genreService.searchGenresByName(query, pageable));
    }

    @PostMapping("/batch")
    public ResponseEntity<List<GenreResponseDTO>> createGenresFromNames(@RequestBody List<String> genreNames) {
        return new ResponseEntity<>(genreService.createGenresFromNames(genreNames), HttpStatus.CREATED);
    }
}
