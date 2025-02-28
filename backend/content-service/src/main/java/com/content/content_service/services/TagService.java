package com.content.content_service.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.content.content_service.models.TagEntity;
import com.content.content_service.repositories.TagRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TagService {
  private final TagRepository tagRepository;

  public TagEntity createTag(TagEntity tag) {
    return tagRepository.save(tag);
  }
  public TagEntity getTagById(String id) {
    return tagRepository.findOneById(id);
  }
  public List<TagEntity> getAllTags() {
    return tagRepository.findAll();
  }
  public void deleteAllTags() {
    tagRepository.deleteAll();
  }
  
}
