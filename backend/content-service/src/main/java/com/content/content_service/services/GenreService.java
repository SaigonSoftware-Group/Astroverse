<<<<<<< HEAD
package com.content.content_service.services;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.exceptions.ValidationException;
import com.content.content_service.exceptions.DuplicateResourceException;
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
    if (genre == null) {
      throw new ValidationException("Genre cannot be null");
    }

    if (genre.getName() == null || genre.getName().trim().isEmpty()) {
      throw new ValidationException("Genre name cannot be empty");
    }

    // Check for existing genre with same name
    if (genreRepository.findByNameIgnoreCase(genre.getName()).isPresent()) {
      throw new DuplicateResourceException("Genre", "name", genre.getName());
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
    if (id == null) {
      throw new ValidationException("Genre ID cannot be null");
    }

    return genreRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Genre", "id", id.toString()));
  }

  public Optional<GenreEntity> getGenreByName(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new ValidationException("Genre name cannot be empty");
    }

    return genreRepository.findByNameIgnoreCase(name);
  }

  public Optional<GenreEntity> getGenreBySlug(String slug) {
    if (slug == null || slug.trim().isEmpty()) {
      throw new ValidationException("Genre slug cannot be empty");
    }

    return genreRepository.findBySlug(slug);
  }

  public Page<GenreEntity> getAllGenres(Pageable pageable) {
    if (pageable == null) {
      throw new ValidationException("Pageable cannot be null");
    }

    return genreRepository.findAll(pageable);
  }

  public Page<GenreEntity> getActiveGenres(Pageable pageable) {
    if (pageable == null) {
      throw new ValidationException("Pageable cannot be null");
    }

    return genreRepository.findByIsActiveTrue(pageable);
  }

  public List<GenreEntity> getAllGenres() {
    return genreRepository.findAll();
  }

  public List<GenreEntity> getActiveGenres() {
    return genreRepository.findByIsActiveTrue();
  }

  public GenreEntity updateGenre(ObjectId id, GenreEntity genreDetails) {
    if (id == null) {
      throw new ValidationException("Genre ID cannot be null");
    }

    if (genreDetails == null) {
      throw new ValidationException("Genre details cannot be null");
    }

    if (genreDetails.getName() == null || genreDetails.getName().trim().isEmpty()) {
      throw new ValidationException("Genre name cannot be empty");
    }

    GenreEntity genre = getGenreById(id);

    // Check if name is being changed and if new name already exists
    if (!genre.getName().equalsIgnoreCase(genreDetails.getName()) &&
        genreRepository.findByNameIgnoreCase(genreDetails.getName()).isPresent()) {
      throw new DuplicateResourceException("Genre", "name", genreDetails.getName());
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
    if (id == null) {
      throw new ValidationException("Genre ID cannot be null");
    }

    GenreEntity genre = getGenreById(id);
    genreRepository.delete(genre);
    log.info("Deleted genre: {}", id);
  }

  public GenreEntity toggleGenreStatus(ObjectId id, boolean isActive) {
    if (id == null) {
      throw new ValidationException("Genre ID cannot be null");
    }

    GenreEntity genre = getGenreById(id);

    genre.setActive(isActive);
    genre.setUpdated(new Date());

    String status = isActive ? "activated" : "deactivated";
    log.info("Genre {} {}: {}", genre.getName(), status, id);
    return genreRepository.save(genre);
  }

  public Page<GenreEntity> searchGenresByName(String query, Pageable pageable) {
    if (query == null || query.trim().isEmpty()) {
      throw new ValidationException("Search query cannot be empty");
    }

    if (pageable == null) {
      throw new ValidationException("Pageable cannot be null");
    }

    log.info("Searching genres with query: {}", query);
    return genreRepository.findByNameContainingIgnoreCase(query, pageable);
  }

  public List<GenreEntity> createGenresFromNames(List<String> genreNames) {
    if (genreNames == null || genreNames.isEmpty()) {
      throw new ValidationException("Genre names list cannot be empty");
    }

    List<GenreEntity> genres = genreNames.stream()
        .map(name -> {
          if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Genre name cannot be empty");
          }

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
=======
package com.content.content_service.services;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.content.content_service.dtos.GenreDTO.GenreBaseDTO;
import com.content.content_service.dtos.GenreDTO.GenreCreateDTO;
import com.content.content_service.dtos.GenreDTO.GenreResponseDTO;
import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.exceptions.ValidationException;
import com.content.content_service.exceptions.DuplicateResourceException;
import com.content.content_service.mappers.GenreMapper;
import com.content.content_service.models.GenreEntity;
import com.content.content_service.repositories.GenreRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenreService {
  private final GenreRepository genreRepository;
  private final GenreMapper genreMapper;

  public GenreResponseDTO createGenre(GenreCreateDTO dto) {
    if (dto == null) {
      throw new ValidationException("Genre cannot be null");
    }

    if (dto.getName() == null || dto.getName().trim().isEmpty()) {
      throw new ValidationException("Genre name cannot be empty");
    }

    // Check for existing genre with same name
    if (genreRepository.findByNameIgnoreCase(dto.getName()).isPresent()) {
      throw new DuplicateResourceException("Genre", "name", dto.getName());
    }

    GenreEntity genre = genreMapper.toEntity(dto);
    
    // Generate slug
    genre.setSlug(generateSlug(genre.getName()));
    
    // Set metadata
    genre.setCreated(new Date());
    genre.setUpdated(new Date());
    genre.setActive(dto.getIsActive() != null ? dto.getIsActive() : true);

    log.info("Creating new genre: {}", genre.getName());
    GenreEntity savedGenre = genreRepository.save(genre);
    return genreMapper.toResponseDTO(savedGenre);
  }

  public GenreResponseDTO getGenreById(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Genre ID cannot be empty");
    }

    GenreEntity genre = genreRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Genre", "id", id));

    return genreMapper.toResponseDTO(genre);
  }

  public GenreResponseDTO getGenreByName(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new ValidationException("Genre name cannot be empty");
    }

    GenreEntity genre = genreRepository.findByNameIgnoreCase(name)
        .orElseThrow(() -> new ResourceNotFoundException("Genre", "name", name));
        
    return genreMapper.toResponseDTO(genre);
  }

  public GenreResponseDTO getGenreBySlug(String slug) {
    if (slug == null || slug.trim().isEmpty()) {
      throw new ValidationException("Genre slug cannot be empty");
    }

    GenreEntity genre = genreRepository.findBySlug(slug)
        .orElseThrow(() -> new ResourceNotFoundException("Genre", "slug", slug));
        
    return genreMapper.toResponseDTO(genre);
  }

  public Page<GenreResponseDTO> getAllGenres(Pageable pageable) {
    if (pageable == null) {
      throw new ValidationException("Pageable cannot be null");
    }

    return genreRepository.findAll(pageable).map(genreMapper::toResponseDTO);
  }

  public Page<GenreResponseDTO> getActiveGenres(Pageable pageable) {
    if (pageable == null) {
      throw new ValidationException("Pageable cannot be null");
    }

    return genreRepository.findByIsActiveTrue(pageable).map(genreMapper::toResponseDTO);
  }

  public List<GenreResponseDTO> getAllGenres() {
    return genreRepository.findAll().stream()
        .map(genreMapper::toResponseDTO)
        .collect(Collectors.toList());
  }

  public List<GenreResponseDTO> getActiveGenres() {
    return genreRepository.findByIsActiveTrue().stream()
        .map(genreMapper::toResponseDTO)
        .collect(Collectors.toList());
  }

  public GenreResponseDTO updateGenre(String id, GenreBaseDTO dto) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Genre ID cannot be empty");
    }

    if (dto == null) {
      throw new ValidationException("Genre details cannot be null");
    }

    GenreEntity genre = genreRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Genre", "id", id));

    // Check if name is being changed and if new name already exists
    if (dto.getName() != null && !dto.getName().trim().isEmpty() && 
        !genre.getName().equalsIgnoreCase(dto.getName()) &&
        genreRepository.findByNameIgnoreCase(dto.getName()).isPresent()) {
      throw new DuplicateResourceException("Genre", "name", dto.getName());
    }

    // Update fields from DTO
    genreMapper.updateEntityFromDTO(dto, genre);
    
    // Update slug if name changed
    if (dto.getName() != null && !dto.getName().trim().isEmpty() && 
        !genre.getName().equalsIgnoreCase(dto.getName())) {
      genre.setSlug(generateSlug(dto.getName()));
    }

    genre.setUpdated(new Date());

    log.info("Updating genre: {}", genre.getId());
    GenreEntity updatedGenre = genreRepository.save(genre);
    return genreMapper.toResponseDTO(updatedGenre);
  }

  public void deleteGenre(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Genre ID cannot be empty");
    }

    GenreEntity genre = genreRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Genre", "id", id));
        
    genreRepository.delete(genre);
    log.info("Deleted genre: {}", id);
  }

  public GenreResponseDTO toggleGenreStatus(String id, boolean isActive) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Genre ID cannot be empty");
    }

    GenreEntity genre = genreRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Genre", "id", id));

    genre.setActive(isActive);
    genre.setUpdated(new Date());

    String status = isActive ? "activated" : "deactivated";
    log.info("Genre {} {}: {}", genre.getName(), status, id);
    
    GenreEntity updatedGenre = genreRepository.save(genre);
    return genreMapper.toResponseDTO(updatedGenre);
  }

  public Page<GenreResponseDTO> searchGenresByName(String query, Pageable pageable) {
    if (query == null || query.trim().isEmpty()) {
      throw new ValidationException("Search query cannot be empty");
    }

    if (pageable == null) {
      throw new ValidationException("Pageable cannot be null");
    }

    log.info("Searching genres with query: {}", query);
    return genreRepository.findByNameContainingIgnoreCase(query, pageable)
        .map(genreMapper::toResponseDTO);
  }

  public List<GenreResponseDTO> createGenresFromNames(List<String> genreNames) {
    if (genreNames == null || genreNames.isEmpty()) {
      throw new ValidationException("Genre names list cannot be empty");
    }

    List<GenreEntity> genres = genreNames.stream()
        .map(name -> {
          if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Genre name cannot be empty");
          }

          Optional<GenreEntity> existingGenre = genreRepository.findByNameIgnoreCase(name);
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
            return genreRepository.save(newGenre);
          }
        }).toList();

    return genres.stream()
        .map(genreMapper::toResponseDTO)
        .collect(Collectors.toList());
  }

  private String generateSlug(String name) {
    // Convert to lowercase and replace spaces and special chars with hyphens
    return name.toLowerCase()
        .replaceAll("[^a-z0-9]", "-")
        .replaceAll("-{2,}", "-")
        .replaceAll("^-|-$", "");
  }
}
>>>>>>> feat/be/VERSE-4
