package com.content.content_service.services;

import java.util.Date;
import java.util.List;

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
    return convertToResponseDTOPage(novelRepository.findAll(pageable));
  }

  public List<NovelResponseDTO> searchNovels(String keyword) {
    if (keyword == null || keyword.trim().isEmpty()) {
      throw new ValidationException("Search keyword cannot be empty");
    }

    log.info("Searching novels with keyword: {}", keyword);
    return convertToResponseDTOList(novelRepository.findByTitleContainingOrDescriptionContaining(keyword, keyword));
  }

  public List<NovelResponseDTO> getNovelsByGenre(String genreId) {
    if (genreId == null || genreId.trim().isEmpty()) {
      throw new ValidationException("Genre ID cannot be empty");
    }

    return convertToResponseDTOList(novelRepository.findByGenreListContaining(genreId));
  }

  public List<NovelResponseDTO> getNovelsByAuthor(String authorId) {
    if (authorId == null || authorId.trim().isEmpty()) {
      throw new ValidationException("Author ID cannot be empty");
    }

    return convertToResponseDTOList(novelRepository.findByAuthorId(authorId));
  }

  public List<NovelResponseDTO> getRecentUpdates(int limit) {
    return convertToResponseDTOList(novelRepository.findTopByOrderByUpdatedDesc(PageRequest.of(0, limit)));
  }

  // Trending and popularity
  public List<NovelResponseDTO> getTrendingNovels() {
    return convertToResponseDTOList(novelRepository.findTop10ByOrderByTotalViewsDesc());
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

}
