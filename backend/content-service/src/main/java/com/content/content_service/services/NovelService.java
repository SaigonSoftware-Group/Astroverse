package com.content.content_service.services;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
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
import com.astro.shared.grpc.AccountInfoResponse;
import com.content.content_service.dtos.RecommendationDTO;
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
  private final SequenceGeneratorServiceClient sequenceGeneratorService;
  private final ContentToAccountServiceClient contentToAccountServiceClient;

  // Author operations//
  public NovelResponseDTO createNovel(NovelCreateDTO dto) {
    NovelEntity novel = novelMapper.toEntity(dto);
    novel.setNovelId(sequenceGeneratorService.generateSequence("novel"));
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

    // NovelEntity existing = novelRepository.findOneById(id)
    NovelEntity existing = novelRepository.findOneByNovelId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));

    // Check for title duplication if title changed
    if (dto.getTitle() != null && !dto.getTitle().trim().isEmpty() &&
        !existing.getTitle().equals(dto.getTitle()) &&
        novelRepository.existsByTitleAndAuthorId(dto.getTitle(), existing.getAuthorId())) {
      throw new DuplicateResourceException("Novel", "title", dto.getTitle());
    }

    // Check ChapterList
    if (dto.getChapterList() != null) {
      existing.setChapterList(dto.getChapterList());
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
    // NovelEntity novel = novelRepository.findOneById(id)
    NovelEntity novel = novelRepository.findOneByNovelId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));

    log.info("Novel found: {}", novel);
    return enrichWithAuthorName(convertToResponseDTO(novel));
  }

  public List<NovelResponseDTO> getNovelsByIds(List<String> novelIds) {
    if (novelIds == null || novelIds.isEmpty()) {
      log.info("Received empty or null list of novel IDs.");
      return new ArrayList<>(); // Return empty list
    }

    // Remove potential duplicates and nulls/blanks just in case
    List<String> distinctValidIds = novelIds.stream()
        .filter(id -> id != null && !id.trim().isEmpty())
        .distinct()
        .collect(Collectors.toList());

    if (distinctValidIds.isEmpty()) {
      log.info("No valid novel IDs provided after filtering.");
      return new ArrayList<>();
    }

    log.info("Fetching novels for IDs: {}", distinctValidIds);
    List<NovelEntity> novels = novelRepository.findByNovelIdIn(distinctValidIds);

    // Optional: Enrich with Genre/Tag Names if needed, like in
    // getNovelsByGenrePaginated
    List<NovelResponseDTO> dtos = convertToResponseDTOList(novels);
    return enrichNovelListWithGenreAndTagNames(dtos);

    // If enrichment is not needed here, just convert
    // return convertToResponseDTOList(novels);
  }

  // Search and discovery
  public List<NovelResponseDTO> getAllNovels() {
    return convertToResponseDTOList(novelRepository.findAll());
  }

  // Pagination
  public Page<NovelResponseDTO> getNovelsPaginated(Pageable pageable) {
    Page<NovelEntity> novelPage = novelRepository.findAll(pageable);
    return enrichPage(convertToResponseDTOPage(novelPage));
  }

  public Page<NovelResponseDTO> getApprovedNovelsPaginated(Pageable pageable) {
    log.info("Fetching approved novels with pagination");
    Page<NovelEntity> novelPage = novelRepository.findByApprovedTrue(pageable);
    log.info("Approved novels found: {}", novelPage);
    return enrichPage(convertToResponseDTOPage(novelPage));
  }

  public Page<NovelResponseDTO> searchNovels(String keyword, Pageable pageable) {
    if (keyword == null || keyword.trim().isEmpty()) {
      throw new ValidationException("Search keyword cannot be empty");
    }

    log.info("Searching novels with keyword: {}", keyword);
    return convertToResponseDTOPage(
        novelRepository.findByTitleContainingOrDescriptionContaining(keyword, keyword, pageable));
  }

  public Page<NovelResponseDTO> getNovelsByGenrePaginated(String genreId, Pageable pageable) {
    if (genreId == null || genreId.trim().isEmpty()) {
      throw new ValidationException("Genre Id cannot be empty");
    }

    // Find the genre entity first to verify it exists
    Optional<GenreEntity> genre = genreRepository.findByGenreId(genreId);
    if (genre.isEmpty()) {

      throw new ResourceNotFoundException("Genre", "Id", genreId);
    }
    log.info("Finding novels by genre: {}", genreId);
    Page<NovelEntity> novelPage = novelRepository.findByGenreListContaining(genreId, pageable);

    // Convert to DTOs and enrich with genre and tag names
    return enrichNovelPageWithGenreAndTagNames(convertToResponseDTOPage(novelPage));
  }

  public Page<NovelResponseDTO> getNovelsByAuthor(String authorId, Pageable pageable) {
    if (authorId == null || authorId.trim().isEmpty()) {
      throw new ValidationException("Author ID cannot be empty");
    }

    return convertToResponseDTOPage(novelRepository.findByAuthorId(authorId, pageable));
  }

  ////////////////////////////////////////////////////////////////////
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

  ////////////////////////////////////////////////////////////////////
  // Get top novels by likes with limit
  public List<NovelResponseDTO> getTopNovelsByLikes(int limit) {
    PageRequest pageRequest = PageRequest.of(0, limit);
    List<NovelEntity> result = novelRepository.findAllSortedByLikes(pageRequest);
    return convertToResponseDTOList(result);
  }

  // Get top novels by likes with pagination
  public Page<NovelResponseDTO> getNovelsPaginatedByLikes(Pageable pageable) {
    Page<NovelEntity> novelPage = novelRepository.findTopByOrderByTotalLikesDesc(pageable);
    return convertToResponseDTOPage(novelPage);
  }

  /////////////////////////////////////////////////////////////////////
  ////////////////////////////////////////////////////////////////////
  // Get top novels by views with limit
  public List<NovelResponseDTO> getTopNovelsByViews(int limit) {
    PageRequest pageRequest = PageRequest.of(0, limit);
    List<NovelEntity> result = novelRepository.findAllSortedByViews(pageRequest);
    return convertToResponseDTOList(result);
  }

  // Get top novels by views with pagination
  public Page<NovelResponseDTO> getNovelsPaginatedByViews(Pageable pageable) {
    Page<NovelEntity> novelPage = novelRepository.findTopByOrderByTotalViewsDesc(pageable);
    return convertToResponseDTOPage(novelPage);
  }

  /////////////////////////////////////////////////////////////////////
  ////////////////////////////////////////////////////////////////////
  // Get top novels by upvotes
  public List<NovelResponseDTO> getTopNovelsByUpvotes(int limit) {
    PageRequest pageRequest = PageRequest.of(0, limit);
    List<NovelEntity> result = novelRepository.findAllSortedByUpvotes(pageRequest);
    return convertToResponseDTOList(result);
  }

  // Get top novels by upvotes with pagination
  public Page<NovelResponseDTO> getNovelsPaginatedByUpVotes(Pageable pageable) {
    Page<NovelEntity> novelPage = novelRepository.findTopByOrderByTotalUpvotesDesc(pageable);
    return convertToResponseDTOPage(novelPage);
  }

  ////////////////////////////////////////////////////////////////
  // Get top novels by follows
  public List<NovelResponseDTO> getTopNovelsByFollows(int limit) {
    PageRequest pageRequest = PageRequest.of(0, limit);
    List<NovelEntity> result = novelRepository.findAllSortedByFollows(pageRequest);
    return convertToResponseDTOList(result);
  }

  // Get top novels by follows with pagination
  public Page<NovelResponseDTO> getNovelsPaginatedByFollows(Pageable pageable) {
    Page<NovelEntity> novelPage = novelRepository.findTopByOrderByTotalFollowDesc(pageable);
    return convertToResponseDTOPage(novelPage);
  }

  // Get newbie recommendations
  public List<RecommendationDTO> getNewbieRecommendations(int limit) {
    // First, get the top 100 novels by total views
    List<NovelEntity> topViewedNovels = novelRepository.findTop100ByOrderByTotalViewsDesc(PageRequest.of(0, 100));

    // If we have fewer than 'limit' novels, return all we have
    if (topViewedNovels.size() <= limit) {
      return novelMapper.toRecommendationDTOList(topViewedNovels);
    }

    // Otherwise, select 'limit' random novels from the top 100
    Collections.shuffle(topViewedNovels);
    List<NovelEntity> randomSelection = topViewedNovels.subList(0, limit);

    // Convert to Page object and return
    return novelMapper.toRecommendationDTOList(randomSelection);
  }

  // Approved and reject novels: Set approve to true
  public NovelResponseDTO approveNovel(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Novel ID cannot be empty");
    }

    NovelEntity novel = novelRepository.findOneByNovelId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));

    novel.setApproved(true);
    log.info("Approving novel: {}", id);
    return convertToResponseDTO(novelRepository.save(novel));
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
  public void deleteNovel(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Novel ID cannot be empty");
    }

    // NovelEntity novel = novelRepository.findOneById(id)
    NovelEntity novel = novelRepository.findOneByNovelId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", id));

    try {
      log.info("Deleting chapters for novel with ID: {}", id);
      chapterRepository.deleteByNovelId(id);
      log.info("Chapters deleted successfully for novel with ID: {}", id);
    } catch (Exception e) {
      log.error("Error occurred while deleting chapters for novel with ID: {}", id, e);
      // throw e;
    }

    log.info("Deleting novel: {}", id);
    novelRepository.delete(novel);
    log.info("Novel entity deleted successfully with ID: {}", id);
    // return true;
  }

  public void deleteAllNovels() {
    novelRepository.deleteAll();
    log.warn("All novels have been deleted");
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

  private List<String> createFromTagList(List<String> tagNames) {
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
                .tagId(sequenceGeneratorService.generateSequence("tag"))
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
        .map(TagEntity::getTagId)
        .collect(Collectors.toList());
  }

  private List<String> createFromGenreList(List<String> genreNames) {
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
                .genreId(sequenceGeneratorService.generateSequence("genre"))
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
        .map(genre -> genre.getGenreId())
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
                  Optional<GenreEntity> genre = genreRepository.findByGenreId(genreId);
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
                  Optional<TagEntity> tag = tagRepository.findByTagId(tagId);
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
              Optional<GenreEntity> genre = genreRepository.findByGenreId(genreId);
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
              Optional<TagEntity> tag = tagRepository.findByTagId(tagId);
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

  public NovelResponseDTO convertToResponseDTO(NovelEntity novel) {
    return novelMapper.toResponseDTO(novel);
  }

  public List<NovelResponseDTO> convertToResponseDTOList(List<NovelEntity> novels) {
    return novelMapper.toResponseDTOList(novels);
  }

  public Page<NovelResponseDTO> convertToResponseDTOPage(Page<NovelEntity> novelPage) {
    return novelPage.map(novelMapper::toResponseDTO);
  }

  public List<RecommendationDTO> convertToRecommendationDTOList(List<NovelEntity> novels) {
    return novelMapper.toRecommendationDTOList(novels);
  }

  public NovelResponseDTO enrichWithAuthorName(NovelResponseDTO novel) {
    if (novel.getAuthorId() != null) {
      List<AccountInfoResponse> authorInfos = contentToAccountServiceClient
          .getAccountInfos(List.of(novel.getAuthorId()));
      AccountInfoResponse authorInfo = authorInfos.stream()
          .filter(info -> info.getAccountId().equals(novel.getAuthorId()))
          .findFirst()
          .orElse(null);
      novel.setAuthorName(authorInfo != null ? authorInfo.getAccountName() : "Unknown Author");
    }

    return novel;
  }
  public Page<NovelResponseDTO> enrichPage(Page<NovelResponseDTO> novelPage) {
    if (novelPage == null || novelPage.isEmpty()) {
      return Page.empty();
    }

    // Map each novel in the page, keeping pagination metadata intact
    return novelPage.map(novel -> {
      // Enrich with author name
      return enrichWithAuthorName(novel);
    });
  }

  public List<NovelEntity> generateAndSaveSlugsForAllNovels() {
    // Retrieve all novels from the database
    List<NovelEntity> novels = novelRepository.findAll();

    // Iterate through the list and generate/set the slug for each novel
    for (NovelEntity novel : novels) {
      String title = novel.getTitle();
      String slug = generateSlug(title);
      novel.setSlug(slug);
    }

    // Save all updated novels back to the database
    // This will perform an update operation for each entity in the list
    return novelRepository.saveAll(novels);
  }

}
