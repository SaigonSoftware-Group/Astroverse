package com.content.content_service.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.context.request.ServletWebRequest;

import com.astro.shared.grpc.AccountInfoResponse;
import com.content.content_service.dtos.ChapterDTO.ChapterBaseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterCreateDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterResponseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterSummaryDTO;
import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.exceptions.ValidationException;
import com.content.content_service.mappers.ChapterMapper;
import com.content.content_service.models.ChapterEntity;
import com.content.content_service.models.NovelEntity;
import com.content.content_service.repositories.ChapterRepository;
import com.content.content_service.repositories.NovelRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChapterService {
  private final ChapterRepository chapterRepository;
  private final NovelRepository novelRepository;
  private final ChapterMapper chapterMapper;
  private final SequenceGeneratorServiceClient sequenceGeneratorService;
  private final ContentToAccountServiceClient contentToAccountServiceClient;
  private final RedisService redisService;

  public ChapterResponseDTO createChapter(ChapterCreateDTO dto) {
    // Validate required fields - already handled by @NotBlank annotations
    novelRepository.findOneByNovelId(dto.getNovelId())
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", dto.getNovelId()));
    ChapterEntity chapter = chapterMapper.toEntity(dto);
    chapter.setChapterId(sequenceGeneratorService.generateSequence("chapter"));
    // Set initial values
    chapter.setCreated(new Date());
    chapter.setUpdated(new Date());
    chapter.setWordCount(calculateWordCount(chapter.getContent()));
    chapter.setViewCount(0);
    chapter.setApproved(false);
    // If status not specified, default to DRAFT
    // chapter.setStatus("DRAFT");

    log.info("Creating new chapter: {}", chapter.getTitle());
    ChapterEntity savedChapter = chapterRepository.save(chapter);
    // Update the novel's ChapterList, the chapter count and word count will
    // recalculate
    // when the chapter is approved or disapproved
    NovelEntity novel = novelRepository.findOneByNovelId(chapter.getNovelId())
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", chapter.getNovelId()));
    if (novel.getChapterList() == null) {
      novel.setChapterList(new ArrayList<>());
    }
    novel.getChapterList().add(savedChapter.getChapterId());
    novelRepository.save(novel);
    return chapterMapper.toResponseDTO(savedChapter);
  }

  public int calculateWordCount(String content) {
    if (content == null || content.isEmpty()) {
      return 0;
    }
    return content.split("\\s+").length;
  }

  // Get a single chapter by ID
  public ChapterResponseDTO getChapterById(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    // ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
    ChapterEntity chapter = chapterRepository.findByChapterId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));

    return enrichRespond(chapterMapper.toResponseDTO(chapter));
  }

  // Get all chapters for a novel
  public List<ChapterSummaryDTO> getChaptersByNovelId(String novelId) {
    if (novelId == null || novelId.trim().isEmpty()) {
      throw new ValidationException("Story ID cannot be empty");
    }

    List<ChapterEntity> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
    return chapters.stream()
        .map(chapterMapper::toSummaryDTO)
        .collect(Collectors.toList());
  }

  public List<ChapterResponseDTO> getChaptersByIds(List<String> chapterIds) {
    List<ChapterEntity> chapters = chapterRepository.findByChapterIdIn(chapterIds);
    log.info("Found {} for the given IDs", chapters);
    return chapters.stream()
        .map(chapterMapper::toResponseDTO)
        .collect(Collectors.toList());
  }

  // Update an existing chapter
  public ChapterResponseDTO updateChapter(String id, ChapterBaseDTO dto) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    // ChapterEntity existingChapter = chapterRepository.findById(new ObjectId(id))
    ChapterEntity existingChapter = chapterRepository.findByChapterId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));

    // Update entity from DTO (only non-null fields)
    chapterMapper.updateEntityFromDTO(dto, existingChapter);

    // Update metadata
    existingChapter.setUpdated(new Date());

    // Recalculate word count if content was updated
    existingChapter.setWordCount(calculateWordCount(existingChapter.getContent()));

    log.info("Updating chapter with ID: {}", id);
    ChapterEntity updatedChapter = chapterRepository.save(existingChapter);
    return chapterMapper.toResponseDTO(updatedChapter);
  }

  // Delete a chapter
  public void deleteChapter(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    // ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
    ChapterEntity chapter = chapterRepository.findByChapterId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));

    chapterRepository.delete(chapter);
    // Update the novel's chapter list
    NovelEntity novel = novelRepository.findOneByNovelId(chapter.getNovelId())
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", chapter.getNovelId()));
    if (novel.getChapterList() != null) {
      novel.getChapterList().remove(chapter.getChapterId());
      novelRepository.save(novel);
    } else {
      log.warn("Novel with ID {} has no chapters to delete", chapter.getNovelId());
    }

    log.info("Deleted chapter with ID: {}", id);
  }

  // Publish a chapter
  public ChapterResponseDTO publishChapter(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    // ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
    ChapterEntity chapter = chapterRepository.findByChapterId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));

    chapter.setStatus("PUBLISHED");
    chapter.setUpdated(new Date());

    log.info("Publishing chapter with ID: {}", id);
    ChapterEntity publishedChapter = chapterRepository.save(chapter);
    return chapterMapper.toResponseDTO(publishedChapter);
  }

  // Increment view count
  public ChapterResponseDTO incrementViewCount(String accountId, String novelId, String chapterId) {
    if (chapterId == null || chapterId.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }
    // if (chapterId == null || chapterId.trim().isEmpty() || accountId == null || accountId.trim().isEmpty()) {
    //   throw new ValidationException("Chapter ID cannot be empty");
    // }
    // boolean isLegal = redisService.recordAccountReadChapter(accountId, novelId, chapterId);

    // if (!isLegal) {
    //   log.info("Chapter {} has been read by account {} in less than 1 min", chapterId, accountId);
    //   return null; // or throw an exception if you want to enforce the rule strictly
    // }

    // ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
    ChapterEntity chapter = chapterRepository.findByChapterId(chapterId)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", chapterId));

    chapter.setViewCount(chapter.getViewCount() + 1);
    ChapterEntity updatedChapter = chapterRepository.save(chapter);

    NovelEntity novel = novelRepository.findOneByNovelId(chapter.getNovelId())
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", chapter.getNovelId()));
    novel.setTotalViews(novel.getTotalViews() + 1);
    novelRepository.save(novel);
    return chapterMapper.toResponseDTO(updatedChapter);
  }

  // Get chapters by status
  public List<ChapterResponseDTO> getChaptersByStatus(String novelId, String status) {
    if (novelId == null || novelId.trim().isEmpty()) {
      throw new ValidationException("Story ID cannot be empty");
    }

    if (status == null || status.trim().isEmpty()) {
      throw new ValidationException("Status cannot be empty");
    }

    List<ChapterEntity> chapters = chapterRepository.findByNovelIdAndStatusOrderByChapterNumberAsc(
        novelId, status);
    return chapters.stream()
        .map(chapterMapper::toResponseDTO)
        .collect(Collectors.toList());
  }

  // Toggle premium status
  public ChapterResponseDTO togglePremiumStatus(String id, boolean isPremium) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    // ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
    ChapterEntity chapter = chapterRepository.findByChapterId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));

    chapter.setPremium(isPremium);
    chapter.setUpdated(new Date());

    log.info("Setting premium status to {} for chapter with ID: {}", isPremium, id);
    ChapterEntity updatedChapter = chapterRepository.save(chapter);
    return chapterMapper.toResponseDTO(updatedChapter);
  }

  // Approved chapters to true
  public ChapterResponseDTO approveChapter(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    // ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
    ChapterEntity chapter = chapterRepository.findByChapterId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));

    chapter.setApproved(true);
    chapter.setUpdated(new Date());
    log.info("Setting approved status to true for chapter with ID: {}", id);
    ChapterEntity updatedChapter = chapterRepository.save(chapter);
    // Update novel's chapter list and chapter count
    NovelEntity novel = novelRepository.findOneByNovelId(chapter.getNovelId())
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", chapter.getNovelId()));
    refreshChapterCount(novel.getNovelId());

    return chapterMapper.toResponseDTO(updatedChapter);
  }

  // Approved chapters to false
  public ChapterResponseDTO disapproveChapter(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    // ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
    ChapterEntity chapter = chapterRepository.findByChapterId(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));

    chapter.setApproved(false);
    chapter.setUpdated(new Date());
    log.info("Setting approved status to false for chapter with ID: {}", id);
    ChapterEntity updatedChapter = chapterRepository.save(chapter);
    // Update novel's chapter list and chapter count
    NovelEntity novel = novelRepository.findOneByNovelId(chapter.getNovelId())
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", chapter.getNovelId()));
    novel.setChapterCount(novel.getChapterCount() - 1);
    novel.setWordCount(novel.getWordCount() - chapter.getWordCount());
    novelRepository.save(novel);

    return chapterMapper.toResponseDTO(updatedChapter);
  }

  // Search chapters by title
  public List<ChapterResponseDTO> searchChaptersByTitle(String query) {
    if (query == null || query.trim().isEmpty()) {
      throw new ValidationException("Search query cannot be empty");
    }

    log.info("Searching chapters with query: {}", query);
    List<ChapterEntity> chapters = chapterRepository.findByTitleContainingIgnoreCase(query);
    return chapters.stream()
        .map(chapterMapper::toResponseDTO)
        .collect(Collectors.toList());
  }

  // Get popular chapters
  public List<ChapterResponseDTO> getPopularChapters(int limit) {
    if (limit <= 0) {
      throw new ValidationException("Limit must be greater than zero");
    }

    List<ChapterEntity> chapters = chapterRepository.findByStatusOrderByViewCountDesc("PUBLISHED");
    return chapters.stream()
        .limit(limit)
        .map(chapterMapper::toResponseDTO)
        .collect(Collectors.toList());
  }

  // Update chapter ordering
  public void updateChaptersOrder(List<String> chapterIds) {
    if (chapterIds == null || chapterIds.isEmpty()) {
      throw new ValidationException("Chapter list cannot be empty");
    }

    for (int i = 0; i < chapterIds.size(); i++) {
      final String chapterId = chapterIds.get(i);
      // ChapterEntity chapter = chapterRepository.findById(new ObjectId(chapterId))
      ChapterEntity chapter = chapterRepository.findByChapterId(chapterId)
          .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", chapterId));

      chapter.setChapterNumber(i + 1);
      chapter.setUpdated(new Date());
      chapterRepository.save(chapter);
    }
    log.info("Updated order for {} chapters", chapterIds.size());
  }

  // Get last chapter
  public ChapterResponseDTO getLastChapter(String novelId) {
    if (novelId == null || novelId.trim().isEmpty()) {
      throw new ValidationException("Story ID cannot be empty");
    }

    ChapterEntity chapter = chapterRepository.findFirstByNovelIdOrderByChapterNumberDesc(novelId);
    if (chapter == null) {
      throw new ResourceNotFoundException("Chapter", "novelId", novelId);
    }
    return chapterMapper.toResponseDTO(chapter);
  }

  // Get first chapter
  public ChapterResponseDTO getFirstChapter(String novelId) {
    if (novelId == null || novelId.trim().isEmpty()) {
      throw new ValidationException("Story ID cannot be empty");
    }

    ChapterEntity chapter = chapterRepository.findFirstByNovelIdOrderByChapterNumberAsc(novelId);
    if (chapter == null) {
      throw new ResourceNotFoundException("Chapter", "novelId", novelId);
    }
    return chapterMapper.toResponseDTO(chapter);
  }

  public void refreshChapterCount(String novelId) {
    if (novelId == null || novelId.trim().isEmpty()) {
      throw new ValidationException("Story ID cannot be empty");
    }

    List<ChapterEntity> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(novelId);
    int totalWordCount = 0;
    for (ChapterEntity chapter : chapters) {
      totalWordCount += chapter.getWordCount();
    }

    NovelEntity novel = novelRepository.findOneByNovelId(novelId)
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", novelId));
    novel.setWordCount(totalWordCount);
    novel.setChapterCount(chapters.size());
    novelRepository.save(novel);
    log.info("Updated chapter count for novel with ID: {}", novelId);
  }

  public ChapterResponseDTO enrichRespond(ChapterResponseDTO chapterResponseDTO) {

    NovelEntity novel = novelRepository.findOneByNovelId(chapterResponseDTO.getNovelId())
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", chapterResponseDTO.getNovelId()));
    chapterResponseDTO.setNovelTitle(novel.getTitle());
    if (novel.getAuthorId() != null) {
      List<AccountInfoResponse> authorInfos = contentToAccountServiceClient
          .getAccountInfos(List.of(novel.getAuthorId()));
      AccountInfoResponse authorInfo = authorInfos.stream()
          .filter(info -> info.getAccountId().equals(novel.getAuthorId()))
          .findFirst()
          .orElse(null);
      chapterResponseDTO.setAuthorName(authorInfo != null ? authorInfo.getAccountName() : "Unknown Author");
    }
    return chapterResponseDTO;
  }
}