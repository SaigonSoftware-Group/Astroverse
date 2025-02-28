package com.content.content_service.services;
import java.util.List;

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
    return chapterRepository.save(chapter);
  }
  public ChapterEntity getChapterById(String id) {
    return chapterRepository.findOneById(id);
  }
  public List<ChapterEntity> getAllChapters() {
    return chapterRepository.findAll();
  }
  public void deleteAllChapters() {
    chapterRepository.deleteAll();
  }
}
