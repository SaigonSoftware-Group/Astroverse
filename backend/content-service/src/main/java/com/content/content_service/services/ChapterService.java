<<<<<<< HEAD
package com.content.content_service.services;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.exceptions.ValidationException;
import com.content.content_service.models.ChapterEntity;
import com.content.content_service.repositories.ChapterRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChapterService {
  private final ChapterRepository chapterRepository;

  public ChapterEntity createChapter(ChapterEntity chapter) {
    // Validate required fields
    if (chapter.getTitle() == null || chapter.getTitle().trim().isEmpty()) {
      throw new ValidationException("Chapter title cannot be empty");
    }

    if (chapter.getStoryId() == null) {
      throw new ValidationException("Story ID must be specified");
    }

    // Set initial values
    if (chapter.getCreated() == null) {
      chapter.setCreated(new Date());
    }
    chapter.setUpdated(new Date());
    chapter.setWordCount(calculateWordCount(chapter.getContent()));
    chapter.setViewCount(0);
    // If status not specified, default to DRAFT
    if (chapter.getStatus() == null) {
      chapter.setStatus("DRAFT");
    }

    log.info("Creating new chapter: {}", chapter.getTitle());
    return chapterRepository.save(chapter);
  }

  public int calculateWordCount(String content) {
    if (content == null || content.isEmpty()) {
      return 0;
    }
    return content.split("\\s+").length;
  }

  // Get a single chapter by ID
  public ChapterEntity getChapterById(ObjectId id) {
    return chapterRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id.toString()));
  }

  // Get all chapters for a story
  public List<ChapterEntity> getChaptersByStoryId(ObjectId storyId) {
    if (storyId == null) {
      throw new ValidationException("Story ID cannot be null");
    }
    return chapterRepository.findByStoryIdOrderByChapterNumberAsc(storyId);
  }

  // Update an existing chapter
  public ChapterEntity updateChapter(ObjectId id, ChapterEntity chapterDetails) {
    if (id == null) {
      throw new ValidationException("Chapter ID cannot be null");
    }

    if (chapterDetails.getTitle() == null || chapterDetails.getTitle().trim().isEmpty()) {
      throw new ValidationException("Chapter title cannot be empty");
    }

    ChapterEntity chapter = getChapterById(id);

    // Update fields
    chapter.setTitle(chapterDetails.getTitle());
    chapter.setAltTitle(chapterDetails.getAltTitle());
    chapter.setContent(chapterDetails.getContent());
    chapter.setChapterNumber(chapterDetails.getChapterNumber());
    chapter.setStatus(chapterDetails.getStatus());
    chapter.setPremium(chapterDetails.isPremium());

    // Update metadata
    chapter.setUpdated(new Date());
    chapter.setWordCount(calculateWordCount(chapter.getContent()));

    log.info("Updating chapter with ID: {}", id);
    return chapterRepository.save(chapter);
  }

  // Delete a chapter
  public void deleteChapter(ObjectId id) {
    if (id == null) {
      throw new ValidationException("Chapter ID cannot be null");
    }

    ChapterEntity chapter = getChapterById(id);
    chapterRepository.delete(chapter);
    log.info("Deleted chapter with ID: {}", id);
  }

  // Publish a chapter
  public ChapterEntity publishChapter(ObjectId id) {
    if (id == null) {
      throw new ValidationException("Chapter ID cannot be null");
    }

    ChapterEntity chapter = getChapterById(id);
    chapter.setStatus("PUBLISHED");
    chapter.setUpdated(new Date());

    log.info("Publishing chapter with ID: {}", id);
    return chapterRepository.save(chapter);
  }

  // Increment view count
  public ChapterEntity incrementViewCount(ObjectId id) {
    if (id == null) {
      throw new ValidationException("Chapter ID cannot be null");
    }

    ChapterEntity chapter = getChapterById(id);
    chapter.setViewCount(chapter.getViewCount() + 1);
    return chapterRepository.save(chapter);
  }

  // Get chapters by status
  public List<ChapterEntity> getChaptersByStatus(ObjectId storyId, String status) {
    if (storyId == null) {
      throw new ValidationException("Story ID cannot be null");
    }

    if (status == null || status.trim().isEmpty()) {
      throw new ValidationException("Status cannot be empty");
    }

    return chapterRepository.findByStoryIdAndStatusOrderByChapterNumberAsc(storyId, status);
  }

  // Toggle premium status
  public ChapterEntity togglePremiumStatus(ObjectId id, boolean isPremium) {
    if (id == null) {
      throw new ValidationException("Chapter ID cannot be null");
    }

    ChapterEntity chapter = getChapterById(id);
    chapter.setPremium(isPremium);
    chapter.setUpdated(new Date());

    log.info("Setting premium status to {} for chapter with ID: {}", isPremium, id);
    return chapterRepository.save(chapter);
  }

  // Search chapters by title
  public List<ChapterEntity> searchChaptersByTitle(String query) {
    if (query == null || query.trim().isEmpty()) {
      throw new ValidationException("Search query cannot be empty");
    }

    log.info("Searching chapters with query: {}", query);
    return chapterRepository.findByTitleContainingIgnoreCase(query);
  }

  // Get popular chapters
  public List<ChapterEntity> getPopularChapters(int limit) {
    if (limit <= 0) {
      throw new ValidationException("Limit must be greater than zero");
    }

    return chapterRepository.findByStatusOrderByViewCountDesc("PUBLISHED");
  }

  // Update chapter ordering
  public void updateChaptersOrder(List<ChapterEntity> chapters) {
    if (chapters == null || chapters.isEmpty()) {
      throw new ValidationException("Chapter list cannot be empty");
    }

    for (int i = 0; i < chapters.size(); i++) {
      ChapterEntity chapter = chapters.get(i);
      chapter.setChapterNumber(i + 1);
      chapter.setUpdated(new Date());
      chapterRepository.save(chapter);
    }
    log.info("Updated order for {} chapters", chapters.size());
  }

  // Get last chapter
  public ChapterEntity getLastChapter(ObjectId storyId) {
    if (storyId == null) {
      throw new ValidationException("Story ID cannot be null");
    }

    ChapterEntity chapter = chapterRepository.findFirstByStoryIdOrderByChapterNumberDesc(storyId);
    if (chapter == null) {
      throw new ResourceNotFoundException("Chapter", "storyId", storyId.toString());
    }
    return chapter;
  }

  // Get first chapter
  public ChapterEntity getFirstChapter(ObjectId storyId) {
    if (storyId == null) {
      throw new ValidationException("Story ID cannot be null");
    }

    ChapterEntity chapter = chapterRepository.findFirstByStoryIdOrderByChapterNumberAsc(storyId);
    if (chapter == null) {
      throw new ResourceNotFoundException("Chapter", "storyId", storyId.toString());
    }
    return chapter;
  }
}
=======
package com.content.content_service.services;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import com.content.content_service.dtos.ChapterDTO.ChapterBaseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterCreateDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterResponseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterSummaryDTO;
import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.exceptions.ValidationException;
import com.content.content_service.mappers.ChapterMapper;
import com.content.content_service.models.ChapterEntity;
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

  public ChapterResponseDTO createChapter(ChapterCreateDTO dto) {
    // Validate required fields - already handled by @NotBlank annotations
    novelRepository.findOneById(dto.getNovelId())
        .orElseThrow(() -> new ResourceNotFoundException("Novel", "id", dto.getNovelId()));

    ChapterEntity chapter = chapterMapper.toEntity(dto);
    // Set initial values
    chapter.setCreated(new Date());
    chapter.setUpdated(new Date());
    chapter.setWordCount(calculateWordCount(chapter.getContent()));
    chapter.setViewCount(0);
    
    // If status not specified, default to DRAFT
    if (chapter.getStatus() == null) {
      chapter.setStatus("DRAFT");
    }

    log.info("Creating new chapter: {}", chapter.getTitle());
    ChapterEntity savedChapter = chapterRepository.save(chapter);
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
    
    ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));
    
    return chapterMapper.toResponseDTO(chapter);
  }

  // Get all chapters for a novel
  public List<ChapterSummaryDTO> getChaptersByNovelId(String novelId) {
    if (novelId == null || novelId.trim().isEmpty()) {
      throw new ValidationException("Story ID cannot be empty");
    }
    
    List<ChapterEntity> chapters = chapterRepository.findByNovelIdOrderByChapterNumberAsc(new ObjectId(novelId));
    return chapters.stream()
        .map(chapterMapper::toSummaryDTO)
        .collect(Collectors.toList());
  }

  // Update an existing chapter
  public ChapterResponseDTO updateChapter(String id, ChapterBaseDTO dto) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    ChapterEntity existingChapter = chapterRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));

    // Update entity from DTO (only non-null fields)
    chapterMapper.updateEntityFromDTO(dto, existingChapter);

    // Update metadata
    existingChapter.setUpdated(new Date());
    
    // Recalculate word count if content was updated
    if (dto.getContent() != null) {
      existingChapter.setWordCount(calculateWordCount(existingChapter.getContent()));
    }

    log.info("Updating chapter with ID: {}", id);
    ChapterEntity updatedChapter = chapterRepository.save(existingChapter);
    return chapterMapper.toResponseDTO(updatedChapter);
  }

  // Delete a chapter
  public void deleteChapter(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));
        
    chapterRepository.delete(chapter);
    log.info("Deleted chapter with ID: {}", id);
  }

  // Publish a chapter
  public ChapterResponseDTO publishChapter(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));
        
    chapter.setStatus("PUBLISHED");
    chapter.setUpdated(new Date());

    log.info("Publishing chapter with ID: {}", id);
    ChapterEntity publishedChapter = chapterRepository.save(chapter);
    return chapterMapper.toResponseDTO(publishedChapter);
  }

  // Increment view count
  public ChapterResponseDTO incrementViewCount(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));
        
    chapter.setViewCount(chapter.getViewCount() + 1);
    ChapterEntity updatedChapter = chapterRepository.save(chapter);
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
        new ObjectId(novelId), status);
    return chapters.stream()
        .map(chapterMapper::toResponseDTO)
        .collect(Collectors.toList());
  }

  // Toggle premium status
  public ChapterResponseDTO togglePremiumStatus(String id, boolean isPremium) {
    if (id == null || id.trim().isEmpty()) {
      throw new ValidationException("Chapter ID cannot be empty");
    }

    ChapterEntity chapter = chapterRepository.findById(new ObjectId(id))
        .orElseThrow(() -> new ResourceNotFoundException("Chapter", "id", id));
        
    chapter.setPremium(isPremium);
    chapter.setUpdated(new Date());

    log.info("Setting premium status to {} for chapter with ID: {}", isPremium, id);
    ChapterEntity updatedChapter = chapterRepository.save(chapter);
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
      ChapterEntity chapter = chapterRepository.findById(new ObjectId(chapterId))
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

    ChapterEntity chapter = chapterRepository.findFirstByNovelIdOrderByChapterNumberDesc(new ObjectId(novelId));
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

    ChapterEntity chapter = chapterRepository.findFirstByNovelIdOrderByChapterNumberAsc(new ObjectId(novelId));
    if (chapter == null) {
      throw new ResourceNotFoundException("Chapter", "novelId", novelId);
    }
    return chapterMapper.toResponseDTO(chapter);
  }
}
>>>>>>> feat/be/VERSE-4
