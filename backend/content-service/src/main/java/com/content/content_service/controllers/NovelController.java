package com.content.content_service.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.content.content_service.models.NovelEntity;
import com.content.content_service.services.NovelService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/story")
@RequiredArgsConstructor
public class NovelController {
  private final NovelService storyService;

  @PostMapping("/add")
  public NovelEntity createStory(@RequestBody NovelEntity story) {
    return storyService.createStory(story);
  }
  @PostMapping("/:id")
  public NovelEntity getStory(@RequestParam String id) {
    return storyService.getStoryById(id);
  }
  @PostMapping("/list")
  public List<NovelEntity> getStoryList() {
    return storyService.getAllStories();
  }
  @DeleteMapping("/all")
  public void deleteAllStories() {
    storyService.deleteAllStories();
  }
}
