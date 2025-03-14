<<<<<<< HEAD
package com.content.content_service.services;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.exceptions.ValidationException;
import com.content.content_service.dtos.NovelDTO.NovelBaseDTO;
import com.content.content_service.dtos.NovelDTO.NovelCreateDTO;
import com.content.content_service.dtos.NovelDTO.NovelResponseDTO;
import com.content.content_service.exceptions.DuplicateResourceException;
import com.content.content_service.models.NovelEntity;
import com.content.content_service.repositories.NovelRepository;
import com.content.content_service.mappers.NovelMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NovelService {
  private final NovelRepository novelRepository;
  private final NovelMapper novelMapper;

  // Author operations//
public NovelResponseDTO createNovel(NovelCreateDTO dto) {
    NovelEntity novel = novelMapper.toEntity(dto);
    
    // Add validation for required fields
    if (novel.getTitle() == null || novel.getTitle().trim().isEmpty()) {
      throw new ValidationException("Novel title cannot be empty");
    }
    if (novel.getAuthorId() == null) {
      throw new ValidationException("Author ID must be specified");
    }
    
    // Check for duplicate title by the same author
    if (novelRepository.existsByTitleAndAuthorId(novel.getTitle(), novel.getAuthorId())) {
      throw new DuplicateResourceException("Novel", "title", novel.getTitle());
    }
    
    // Set default values
    novel.setSlug(generateSlug(novel.getTitle()));
    novel.setCreated(new Date());
    novel.setUpdated(new Date());
    novel.setTotalViews(0);
    novel.setViewsToday(0);
    novel.setViewsThisWeek(0);
    novel.setViewsThisMonth(0);
    novel.setViewsThisYear(0);

    log.info("Creating new novel: {}", novel.getTitle());
    NovelEntity savedNovel = novelRepository.save(novel);
    return novelMapper.toResponseDTO(savedNovel);
}

public NovelResponseDTO updateNovel(String id, NovelBaseDTO dto) {
  // Validation
  if (id == null || id.trim().isEmpty()) {
    throw new ValidationException("Novel ID cannot be empty");
  }

  if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
    throw new ValidationException("Novel title cannot be empty");
  }

  NovelEntity existing = novelRepository.findOneById(id)
      .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));

  // Check if title is changed and if there's a duplicate
  if (!existing.getTitle().equals(dto.getTitle()) &&
      novelRepository.existsByTitleAndAuthorId(dto.getTitle(), existing.getAuthorId())) {
    throw new DuplicateResourceException("Novel", "title", dto.getTitle());
  }

  // Update the entity with DTO values
  NovelEntity updatedNovel = novelMapper.updateEntityFromDTO(existing, dto);
  
  // Update slug if name changed
  if (!existing.getTitle().equals(updatedNovel.getTitle())) {
    updatedNovel.setSlug(generateSlug(updatedNovel.getTitle()));
  }

  updatedNovel.setUpdated(new Date());

  log.info("Updating novel with ID: {}", id);
  NovelEntity savedNovel = novelRepository.save(updatedNovel);
  return novelMapper.toResponseDTO(savedNovel);
}

  // User operations //
  public NovelEntity getNovelById(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Novel ID cannot be empty");
    }

    return novelRepository.findOneById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));
  }

  // Search and discovery
  public List<NovelEntity> getAllNovels() {
    return novelRepository.findAll();
  }

  // Pagination
  public Page<NovelEntity> getNovelsPaginated(Pageable pageable) {
    return novelRepository.findAll(pageable);
  }

  public List<NovelEntity> searchNovels(String keyword) {
    if (keyword == null || keyword.trim().isEmpty()) {
      throw new ValidationException("Search keyword cannot be empty");
    }

    log.info("Searching novels with keyword: {}", keyword);
    return novelRepository.findByTitleContainingOrDescriptionContaining(keyword, keyword);
  }

  public List<NovelEntity> getNovelsByGenre(String genreId) {
    if (genreId == null || genreId.trim().isEmpty()) {
      throw new ValidationException("Genre ID cannot be empty");
    }

    return novelRepository.findByGenreListContaining(genreId);
  }

  public List<NovelEntity> getNovelsByAuthor(String authorId) {
    if (authorId == null || authorId.trim().isEmpty()) {
      throw new ValidationException("Author ID cannot be empty");
    }

    return novelRepository.findByAuthorId(authorId);
  }

  public List<NovelEntity> getRecentUpdates(int limit) {
    return novelRepository.findTopByOrderByUpdatedDesc(PageRequest.of(0, limit));
  }

  // Trending and popularity
  public List<NovelEntity> getTrendingNovels() {
    return novelRepository.findTop10ByOrderByTotalViewsDesc();
  }

  // Get hot novels by day
  public Page<NovelEntity> getHotNovelsByDay(int limit) {
    return novelRepository.findTopByOrderByViewsTodayDesc(PageRequest.of(0, limit));
  }

  // Get hot novels by week
  public Page<NovelEntity> getHotNovelsByWeek(int limit) {
    return novelRepository.findTopByOrderByViewsThisWeekDesc(PageRequest.of(0, limit));
  }

  // Get hot novels by year
  public Page<NovelEntity> getHotNovelsByYear(int limit) {
    return novelRepository.findTopByOrderByViewsThisYearDesc(PageRequest.of(0, limit));
  }

  // Get top novels by rating
  public Page<NovelEntity> getTopNovelsByRating(int limit) {
    return novelRepository.findTopByOrderByRatingAverageDesc(PageRequest.of(0, limit));
  }

  // Get top novels by likes
  public Page<NovelEntity> getTopNovelsByLikes(int limit) {
    return novelRepository.findTopByOrderByTotalLikesDesc(PageRequest.of(0, limit));
  }

  // Get top novels by views
  public Page<NovelEntity> getTopNovelsByViews(int limit) {
    return novelRepository.findTopByOrderByTotalViewsDesc(PageRequest.of(0, limit));
  }

  // Get top novels by upvotes
  public Page<NovelEntity> getTopNovelsByUpvotes(int limit) {
    return novelRepository.findTopByOrderByTotalUpvotesDesc(PageRequest.of(0, limit));
  }

  // Method to increment view count and update time-based counters
  public NovelEntity incrementViewCount(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Novel ID cannot be empty");
    }

    NovelEntity novel = novelRepository.findOneById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));

    novel.setTotalViews(novel.getTotalViews() + 1);
    novel.setViewsToday(novel.getViewsToday() + 1);
    novel.setViewsThisWeek(novel.getViewsThisWeek() + 1);
    novel.setViewsThisMonth(novel.getViewsThisMonth() + 1);
    novel.setViewsThisYear(novel.getViewsThisYear() + 1);

    log.info("Incrementing view count for novel: {}", id);
    return novelRepository.save(novel);
  }

  @Scheduled(cron = "0 0 0 * * *") // Runs at midnight
  public void resetDailyCounters() {
    novelRepository.resetAllDailyViewCounts();
  }

  @Scheduled(cron = "0 0 0 * * MON") // Runs at midnight on Monday
  public void resetWeeklyCounters() {
    novelRepository.resetAllWeeklyViewCounts();
  }

  @Scheduled(cron = "0 0 0 1 * *") // Runs at midnight on the 1st day of each month
  public void resetMonthlyCounters() {
    novelRepository.resetAllMonthlyViewCounts();
  }

  @Scheduled(cron = "0 0 0 1 1 *") // Runs at midnight on January 1st (New Year)
  public void resetYearlyCounters() {
    novelRepository.resetAllYearlyViewCounts();
  }

  // Admin operations
  public boolean deleteNovel(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Novel ID cannot be empty");
    }

    NovelEntity novel = novelRepository.findOneById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));

    novelRepository.delete(novel);
    log.info("Novel deleted: {}", id);
    return true;
  }

  public void deleteAllNovels() {
    novelRepository.deleteAll();
    log.warn("All novels have been deleted");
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.exceptions.ValidationException;
import com.content.content_service.dtos.NovelDTO.NovelBaseDTO;
import com.content.content_service.dtos.NovelDTO.NovelCreateDTO;
import com.content.content_service.dtos.NovelDTO.NovelResponseDTO;
import com.content.content_service.exceptions.DuplicateResourceException;
import com.content.content_service.models.GenreEntity;
import com.content.content_service.models.NovelEntity;
import com.content.content_service.models.TagEntity;
import com.content.content_service.repositories.ChapterRepository;
import com.content.content_service.repositories.GenreRepository;
import com.content.content_service.repositories.NovelRepository;
import com.content.content_service.repositories.TagRepository;
import com.content.content_service.mappers.NovelMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NovelService {
  private final NovelRepository novelRepository;
  private final NovelMapper novelMapper;
  private final ChapterRepository chapterRepository;
  private final TagRepository tagRepository;
  private final GenreRepository genreRepository;

  // Author operations//
  public NovelResponseDTO createNovel(NovelCreateDTO dto) {
    NovelEntity novel = novelMapper.toEntity(dto);

    // Add validation for required fields
    if (novel.getTitle() == null || novel.getTitle().trim().isEmpty()) {
      throw new ValidationException("Novel title cannot be empty");
    }
    if (novel.getAuthorId() == null) {
      throw new ValidationException("Author ID must be specified");
    }

    // Check for duplicate title by the same author
    if (novelRepository.existsByTitleAndAuthorId(novel.getTitle(), novel.getAuthorId())) {
      throw new DuplicateResourceException("Novel", "title", novel.getTitle());
    }

    // Set default values
    novel.setSlug(generateSlug(novel.getTitle()));
    novel.setCreated(new Date());
    novel.setUpdated(new Date());
    novel.setTotalViews(0);
    novel.setViewsToday(0);
    novel.setViewsThisWeek(0);
    novel.setViewsThisMonth(0);
    novel.setViewsThisYear(0);

    // Process tags and genres if they exist in the DTO
    if (dto.getTagList() != null && !dto.getTagList().isEmpty()) {
      novel.setTagList(createFromTagList(dto.getTagList()));
    }

    if (dto.getGenreList() != null && !dto.getGenreList().isEmpty()) {
      novel.setGenreList(createFromGenreList(dto.getGenreList()));
    }

    log.info("Creating new novel: {}", novel.getTitle());
    NovelEntity savedNovel = novelRepository.save(novel);
    return novelMapper.toResponseDTO(savedNovel);
  }

  public NovelResponseDTO updateNovel(String id, NovelBaseDTO dto) {
    // Validation
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Novel ID cannot be empty");
    }

    NovelEntity existing = novelRepository.findOneById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));

    // Check for title duplication if title changed
    if (dto.getTitle() != null && !dto.getTitle().trim().isEmpty() &&
        !existing.getTitle().equals(dto.getTitle()) &&
        novelRepository.existsByTitleAndAuthorId(dto.getTitle(), existing.getAuthorId())) {
      throw new DuplicateResourceException("Novel", "title", dto.getTitle());
    }

    // Update entity fields from DTO (only non-null fields)
    novelMapper.updateEntityFromDTO(dto, existing);

    // Special case: update slug if title changed
    if (dto.getTitle() != null && !dto.getTitle().trim().isEmpty()) {
      existing.setSlug(generateSlug(dto.getTitle()));
    }

    // Always update timestamp
    existing.setUpdated(new Date());

    log.info("Partially updating novel with ID: {}", id);
    return novelMapper.toResponseDTO(novelRepository.save(existing));
  }

  // User operations //
  public NovelResponseDTO getNovelById(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Novel ID cannot be empty");
    }
    NovelEntity novel = novelRepository.findOneById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));
    return convertToResponseDTO(novel);
  }

  // Search and discovery
  public List<NovelResponseDTO> getAllNovels() {
    return convertToResponseDTOList(novelRepository.findAll());
  }

  // Pagination
  public Page<NovelResponseDTO> getNovelsPaginated(Pageable pageable) {
    Page<NovelEntity> novelPage = novelRepository.findAll(pageable);
    return enrichNovelPageWithGenreAndTagNames(convertToResponseDTOPage(novelPage));
  }

  public List<NovelResponseDTO> searchNovels(String keyword) {
    if (keyword == null || keyword.trim().isEmpty()) {
      throw new ValidationException("Search keyword cannot be empty");
    }

    log.info("Searching novels with keyword: {}", keyword);
    return convertToResponseDTOList(novelRepository.findByTitleContainingOrDescriptionContaining(keyword, keyword));
  }

  public Page<NovelResponseDTO> getNovelsByGenrePaginated(String genreName, Pageable pageable) {
    if (genreName == null || genreName.trim().isEmpty()) {
        throw new ValidationException("Genre name cannot be empty");
    }
    
    // Find the genre entity first to verify it exists
    Optional<GenreEntity> genre = genreRepository.findByNameIgnoreCase(genreName);
    if (genre.isEmpty()) {
        throw new ResourceNotFoundException("Genre", "name", genreName);
    }
    
    log.info("Finding novels by genre: {}", genreName);
    Page<NovelEntity> novelPage = novelRepository.findByGenreListContaining(genre.get().getId(), pageable);
    
    // Convert to DTOs and enrich with genre and tag names
    return enrichNovelPageWithGenreAndTagNames(convertToResponseDTOPage(novelPage));
}

  public Page<NovelResponseDTO> getNovelsByAuthor(String authorId, Pageable pageable) {
    if (authorId == null || authorId.trim().isEmpty()) {
      throw new ValidationException("Author ID cannot be empty");
    }

    return convertToResponseDTOPage(novelRepository.findByAuthorId(new ObjectId(authorId), pageable));
  }

  public Page<NovelResponseDTO> getRecentUpdates(int limit) {
    return convertToResponseDTOPage(novelRepository.findTopByOrderByUpdatedDesc(PageRequest.of(0, limit)));
  }

  // Trending and popularity
  public Page<NovelResponseDTO> getTrendingNovels(Pageable pageable) {
    return convertToResponseDTOPage(novelRepository.findTopByOrderByTotalViewsDesc(pageable));
  }

  // Get hot novels by day
  public Page<NovelResponseDTO> getHotNovelsByDay(int limit) {
    return convertToResponseDTOPage(novelRepository.findTopByOrderByViewsTodayDesc(PageRequest.of(0, limit)));
  }

  // Get hot novels by week
  public Page<NovelResponseDTO> getHotNovelsByWeek(int limit) {
    return convertToResponseDTOPage(novelRepository.findTopByOrderByViewsThisWeekDesc(PageRequest.of(0, limit)));
  }

  // Get hot novels by year
  public Page<NovelResponseDTO> getHotNovelsByYear(int limit) {
    return convertToResponseDTOPage(novelRepository.findTopByOrderByViewsThisYearDesc(PageRequest.of(0, limit)));
  }

  // Get top novels by rating
  public Page<NovelResponseDTO> getTopNovelsByRating(int limit) {
    return convertToResponseDTOPage(novelRepository.findTopByOrderByRatingAverageDesc(PageRequest.of(0, limit)));
  }

  // Get top novels by likes
  public Page<NovelResponseDTO> getTopNovelsByLikes(int limit) {
    return convertToResponseDTOPage(novelRepository.findTopByOrderByTotalLikesDesc(PageRequest.of(0, limit)));
  }

  // Get top novels by views
  public Page<NovelResponseDTO> getTopNovelsByViews(int limit) {
    return convertToResponseDTOPage(novelRepository.findTopByOrderByTotalViewsDesc(PageRequest.of(0, limit)));
  }

  // Get top novels by upvotes
  public Page<NovelResponseDTO> getTopNovelsByUpvotes(int limit) {
    return convertToResponseDTOPage(novelRepository.findTopByOrderByTotalUpvotesDesc(PageRequest.of(0, limit)));
  }

  // Method to increment view count and update time-based counters
  public NovelResponseDTO incrementViewCount(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Novel ID cannot be empty");
    }

    NovelEntity novel = novelRepository.findOneById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));

    novel.setTotalViews(novel.getTotalViews() + 1);
    novel.setViewsToday(novel.getViewsToday() + 1);
    novel.setViewsThisWeek(novel.getViewsThisWeek() + 1);
    novel.setViewsThisMonth(novel.getViewsThisMonth() + 1);
    novel.setViewsThisYear(novel.getViewsThisYear() + 1);

    log.info("Incrementing view count for novel: {}", id);
    return convertToResponseDTO(novelRepository.save(novel));
  }

  @Scheduled(cron = "0 0 0 * * *") // Runs at midnight
  public void resetDailyCounters() {
    novelRepository.resetAllDailyViewCounts();
  }

  @Scheduled(cron = "0 0 0 * * MON") // Runs at midnight on Monday
  public void resetWeeklyCounters() {
    novelRepository.resetAllWeeklyViewCounts();
  }

  @Scheduled(cron = "0 0 0 1 * *") // Runs at midnight on the 1st day of each month
  public void resetMonthlyCounters() {
    novelRepository.resetAllMonthlyViewCounts();
  }

  @Scheduled(cron = "0 0 0 1 1 *") // Runs at midnight on January 1st (New Year)
  public void resetYearlyCounters() {
    novelRepository.resetAllYearlyViewCounts();
  }

  // Admin operations
  public boolean deleteNovel(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Novel ID cannot be empty");
    }

    NovelEntity novel = novelRepository.findOneById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));
    novelRepository.delete(novel);
    chapterRepository.deleteByNovelId(new ObjectId(id));
    log.info("Novel deleted: {}", id);
    return true;
  }

  public void deleteAllNovels() {
    novelRepository.deleteAll();
    log.warn("All novels have been deleted");
  }

  private String generateSlug(String name) {
    // Convert to lowercase and replace spaces and special chars with hyphens
    return name.toLowerCase()
        .replaceAll("[^a-z0-9]", "-")
        .replaceAll("-{2,}", "-")
        .replaceAll("^-|-$", "");
  }

  public NovelResponseDTO convertToResponseDTO(NovelEntity novel) {
    return novelMapper.toResponseDTO(novel);
  }

  public List<NovelResponseDTO> convertToResponseDTOList(List<NovelEntity> novels) {
    return novelMapper.toResponseDTOList(novels);
  }

  public Page<NovelResponseDTO> convertToResponseDTOPage(Page<NovelEntity> novelPage) {
    return novelPage.map(novelMapper::toResponseDTO);
  }

  private List<ObjectId> createFromTagList(List<String> tagNames) {
    if (tagNames == null || tagNames.isEmpty()) {
      return List.of();
    }

    List<TagEntity> tags = tagNames.stream()
        .map(name -> {
          if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Tag name cannot be empty");
          }
          Optional<TagEntity> existingTag = tagRepository.findByNameIgnoreCase(name);

          if (existingTag.isPresent()) {
            TagEntity tag = existingTag.get();
            tag.setUsageCount(tag.getUsageCount() + 1);
            return tag;
          } else {
            TagEntity newTag = TagEntity.builder()
                .name(name)
                .slug(generateSlug(name))
                .usageCount(1)
                .isActive(true)
                .created(new Date())
                .updated(new Date())
                .build();
            return newTag;
          }
        }).toList();

    List<TagEntity> savedTags = tagRepository.saveAll(tags);
    log.info("Processed {} tags for novel", savedTags.size());

    // Extract just the IDs for the novel
    return savedTags.stream()
        .map(TagEntity::getId)
        .collect(Collectors.toList());
  }

  private List<ObjectId> createFromGenreList(List<String> genreNames) {
    if (genreNames == null || genreNames.isEmpty()) {
      return List.of();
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

    log.info("Processed {} genres for novel", genres.size());

    // Extract just the IDs for the novel
    return genres.stream()
        .map(genre -> genre.getId())
        .collect(Collectors.toList());
  }

  public List<NovelResponseDTO> enrichNovelListWithGenreAndTagNames(List<NovelResponseDTO> novels) {
    if (novels == null || novels.isEmpty()) {
      return List.of();
    }

    return novels.stream()
        .map(novel -> {
          // Process genre IDs
          if (novel.getGenreList() != null && !novel.getGenreList().isEmpty()) {
            List<String> genreNames = novel.getGenreList().stream()
                .map(genreId -> {
                  Optional<GenreEntity> genre = genreRepository.findById(genreId);
                  return genre.map(GenreEntity::getName).orElse("Unknown Genre");
                })
                .collect(Collectors.toList());
            novel.setGenreList(genreNames);
          } else {
            novel.setGenreList(List.of());
          }

          // Process tag IDs
          if (novel.getTagList() != null && !novel.getTagList().isEmpty()) {
            List<String> tagNames = novel.getTagList().stream()
                .map(tagId -> {
                  Optional<TagEntity> tag = tagRepository.findById(tagId);
                  return tag.map(TagEntity::getName).orElse("Unknown Tag");
                })
                .collect(Collectors.toList());
            novel.setTagList(tagNames);
          } else {
            novel.setTagList(List.of());
          }

          return novel;
        })
        .collect(Collectors.toList());
  }
  public Page<NovelResponseDTO> enrichNovelPageWithGenreAndTagNames(Page<NovelResponseDTO> novelPage) {
    if (novelPage == null || novelPage.isEmpty()) {
        return Page.empty();
    }
    
    // Map each novel in the page, keeping pagination metadata intact
    return novelPage.map(novel -> {
        // Process genre IDs
        if (novel.getGenreList() != null && !novel.getGenreList().isEmpty()) {
            List<String> genreNames = novel.getGenreList().stream()
                .map(genreId -> {
                    Optional<GenreEntity> genre = genreRepository.findById(genreId);
                    return genre.map(GenreEntity::getName).orElse("Unknown Genre");
                })
                .collect(Collectors.toList());
            novel.setGenreList(genreNames);
        } else {
            novel.setGenreList(List.of());
        }
        
        // Process tag IDs
        if (novel.getTagList() != null && !novel.getTagList().isEmpty()) {
            List<String> tagNames = novel.getTagList().stream()
                .map(tagId -> {
                    Optional<TagEntity> tag = tagRepository.findById(tagId);
                    return tag.map(TagEntity::getName).orElse("Unknown Tag");
                })
                .collect(Collectors.toList());
            novel.setTagList(tagNames);
        } else {
            novel.setTagList(List.of());
        }
        
        return novel;
    });
}


}
>>>>>>> feat/be/VERSE-4
