package com.content.content_service.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.content.content_service.models.NovelEntity;
import com.content.content_service.repositories.NovelRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NovelService {
  private final NovelRepository novelRepository;

  public NovelEntity createStory(NovelEntity story) {
    return novelRepository.save(story);
  }
  public NovelEntity getStoryById(String id) {
    return novelRepository.findOneById(id);
  }
  public List<NovelEntity> getAllStories() {
    return novelRepository.findAll();
  }
  public void deleteAllStories() {
    novelRepository.deleteAll();
  }
  
}

