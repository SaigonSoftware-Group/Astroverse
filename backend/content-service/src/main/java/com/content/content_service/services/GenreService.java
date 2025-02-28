package com.content.content_service.services;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.content.content_service.models.GenreEntity;
import com.content.content_service.repositories.GenreRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenreService {
  private final GenreRepository genreRepository;

  public GenreEntity createGenre(GenreEntity genre) {
    // Check for existing genre with same name
    if (genreRepository.findByNameIgnoreCase(genre.getName()).isPresent()) {
      log.warn("Genre with name '{}' already exists", genre.getName());
      return null;
    }

    // Generate slug if not provided
    if (genre.getSlug() == null || genre.getSlug().isEmpty()) {
      genre.setSlug(generateSlug(genre.getName()));
    }

    genre.setCreated(new Date());
    genre.setUpdated(new Date());
    genre.setActive(true);

    log.info("Creating new genre: {}", genre.getName());
    return genreRepository.save(genre);
  }

  public GenreEntity getGenreById(ObjectId id) {
    return genreRepository.findById(id);
  }

  public Optional<GenreEntity> getGenreByName(String name) {
    return genreRepository.findByNameIgnoreCase(name);
  }

  public Optional<GenreEntity> getGenreBySlug(String slug) {
    return genreRepository.findBySlug(slug);
  }

  public Page<GenreEntity> getAllGenres(Pageable pageable) {
    return genreRepository.findAll(pageable);
  }

  public Page<GenreEntity> getActiveGenres(Pageable pageable) {
    return genreRepository.findByIsActiveTrue(pageable);
  }

  public List<GenreEntity> getAllGenres() {
    return genreRepository.findAll();
  }

  public List<GenreEntity> getActiveGenres() {
    return genreRepository.findByIsActiveTrue();
  }

  public GenreEntity updateGenre(ObjectId id, GenreEntity genreDetails) {
    GenreEntity genre = getGenreById(id);
    if (genre == null) {
      log.error("Genre not found with id: {}", id);
      return null;
    }

    // Check if name is being changed and if new name already exists
    if (!genre.getName().equalsIgnoreCase(genreDetails.getName()) &&
        genreRepository.findByNameIgnoreCase(genreDetails.getName()).isPresent()) {
      log.warn("Cannot update genre. Name '{}' already exists", genreDetails.getName());
      return genre;
    }

    genre.setName(genreDetails.getName());
    genre.setDescription(genreDetails.getDescription());

    // Update slug if name changed
    if (!genre.getName().equalsIgnoreCase(genreDetails.getName())) {
      genre.setSlug(generateSlug(genreDetails.getName()));
    }

    genre.setUpdated(new Date());

    log.info("Updating genre: {}", genre.getId());
    return genreRepository.save(genre);
  }

  public void deleteGenre(ObjectId id) {
    GenreEntity genre = getGenreById(id);
    if (genre != null) {
      genreRepository.delete(genre);
      log.info("Deleted genre: {}", id);
    }
  }

  public GenreEntity toggleGenreStatus(ObjectId id, boolean isActive) {
    GenreEntity genre = getGenreById(id);
    if (genre == null) {
      log.error("Genre not found with id: {}", id);
      return null;
    }

    genre.setActive(isActive);
    genre.setUpdated(new Date());

    String status = isActive ? "activated" : "deactivated";
    log.info("Genre {} {}: {}", genre.getName(), status, id);
    return genreRepository.save(genre);
  }

  public Page<GenreEntity> searchGenresByName(String query, Pageable pageable) {
    log.info("Searching genres with query: {}", query);
    return genreRepository.findByNameContainingIgnoreCase(query, pageable);
  }

  public List<GenreEntity> createGenresFromNames(List<String> genreNames) {
    List<GenreEntity> genres = genreNames.stream()
        .map(name -> {
          Optional<GenreEntity> existingGenre = getGenreByName(name);
          if (existingGenre.isPresent()) {
            return existingGenre.get();
          } else {
            GenreEntity newGenre = GenreEntity.builder()
                .name(name)
                .slug(generateSlug(name))
                .isActive(true)
                .created(new Date())
                .updated(new Date())
                .build();
            return newGenre;
          }
        }).toList();

    return genreRepository.saveAll(genres);
  }

  private String generateSlug(String name) {
    // Convert to lowercase and replace spaces and special chars with hyphens
    return name.toLowerCase()
        .replaceAll("[^a-z0-9]", "-")
        .replaceAll("-{2,}", "-")
        .replaceAll("^-|-$", "");
  }

}
