package com.content.content_service.services;

import java.text.Normalizer;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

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
  private final SequenceGeneratorServiceClient sequenceGeneratorService;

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
    genre.setGenreId(sequenceGeneratorService.generateSequence("genre"));
    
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

    // GenreEntity genre = genreRepository.findById(new ObjectId(id))
    GenreEntity genre = genreRepository.findByGenreId(id)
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

    GenreEntity genre = genreRepository.findByGenreId(id)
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

    GenreEntity genre = genreRepository.findByGenreId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Genre", "id", id));
        
    genreRepository.delete(genre);
    log.info("Deleted genre: {}", id);
  }

  public GenreResponseDTO toggleGenreStatus(String id, boolean isActive) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Genre ID cannot be empty");
    }

    GenreEntity genre = genreRepository.findByGenreId(id)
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
                .genreId(sequenceGeneratorService.generateSequence("genre"))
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

  public static String generateSlug(String name) {
    if (name == null) {
      return ""; // Handle null input
    }

    String slug = name;

    // 1. Normalize the string to decompose characters (e.g., é -> e + ´)
    // NFD is suitable for decomposing most standard diacritics.
    slug = Normalizer.normalize(slug, Normalizer.Form.NFD);

    // 2. Remove combining diacritical marks (Unicode property \p{M})
    // This handles characters like é, à, ü, etc., after normalization.
    slug = slug.replaceAll("\\p{M}", "");

    // 3. Convert to lowercase (using Locale.ENGLISH for consistent a-z range)
    slug = slug.toLowerCase(Locale.ENGLISH);

    // 4. **ADD EXPLICIT REPLACEMENT FOR VIETNAMESE 'đ'**
    // This is needed because 'đ' is not a base character + combining mark
    // that NFD handles in a way suitable for simple \p{M} removal.
    slug = slug.replaceAll("đ", "d"); // Handles lowercase 'đ' after step 3

    // 5. Replace characters that are not a-z, 0-9, or whitespace with hyphens
    // Note: We kept spaces temporarily to handle trimming and multiple spaces.
    slug = slug.replaceAll("[^a-z0-9\\s]", "-");

    // 6. Trim leading/trailing whitespace
    slug = slug.trim();

    // 7. Replace sequences of whitespace with a single hyphen
    slug = slug.replaceAll("\\s+", "-");

    // 8. Replace multiple hyphens with a single hyphen
    slug = slug.replaceAll("-{2,}", "-");

    // 9. Remove leading and trailing hyphens
    slug = slug.replaceAll("^-|-$", "");

    return slug;
  }
}
