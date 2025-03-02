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
