package com.content.content_service.services;
import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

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
    return chapterRepository.findById(id);
  }
  
  // Get all chapters for a story
  public List<ChapterEntity> getChaptersByStoryId(ObjectId storyId) {
    return chapterRepository.findByStoryIdOrderByChapterNumberAsc(storyId);
  }
  
    // Update an existing chapter
    public ChapterEntity updateChapter(ObjectId id, ChapterEntity chapterDetails) {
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
    
    return chapterRepository.save(chapter);
  }
  
  // Delete a chapter
  public void deleteChapter(ObjectId id) {
    ChapterEntity chapter = getChapterById(id);
    chapterRepository.delete(chapter);
  }
  
  // Publish a chapter
  public ChapterEntity publishChapter(ObjectId id) {
    ChapterEntity chapter = getChapterById(id);
    chapter.setStatus("PUBLISHED");
    chapter.setUpdated(new Date());
    return chapterRepository.save(chapter);
  }
  
  // Increment view count
  public ChapterEntity incrementViewCount(ObjectId id) {
    ChapterEntity chapter = getChapterById(id);
    chapter.setViewCount(chapter.getViewCount() + 1);
    return chapterRepository.save(chapter);
  }
  
  // Get chapters by status
  public List<ChapterEntity> getChaptersByStatus(ObjectId storyId, String status) {
    return chapterRepository.findByStoryIdAndStatusOrderByChapterNumberAsc(storyId, status);
  }
  
  // Toggle premium status
  public ChapterEntity togglePremiumStatus(ObjectId id, boolean isPremium) {
    ChapterEntity chapter = getChapterById(id);
    chapter.setPremium(isPremium);
    chapter.setUpdated(new Date());
    return chapterRepository.save(chapter);
  }
  
  // Search chapters by title
  public List<ChapterEntity> searchChaptersByTitle(String query) {
    return chapterRepository.findByTitleContainingIgnoreCase(query);
  }
  
  // Get popular chapters
  public List<ChapterEntity> getPopularChapters(int limit) {
    return chapterRepository.findByStatusOrderByViewCountDesc("PUBLISHED");
  }
  
  // Update chapter ordering
  public void updateChaptersOrder(List<ChapterEntity> chapters) {
    for (int i = 0; i < chapters.size(); i++) {
      ChapterEntity chapter = chapters.get(i);
      chapter.setChapterNumber(i + 1);
      chapter.setUpdated(new Date());
      chapterRepository.save(chapter);
    }
  }
  // Get last chapter
  public ChapterEntity getLastChapter(ObjectId storyId) {
    return chapterRepository.findFirstByStoryIdOrderByChapterNumberDesc(storyId);
  }
  // Get first chapter
  public ChapterEntity getFirstChapter(ObjectId storyId) {
    return chapterRepository.findFirstByStoryIdOrderByChapterNumberAsc(storyId);
  }
}
