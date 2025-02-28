package com.content.content_service.services;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import com.content.content_service.models.CommentEntity;
import com.content.content_service.repositories.CommentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Service
public class CommentService {
  private final CommentRepository commentRepository;

  public CommentEntity createComment(CommentEntity comment) {
    return commentRepository.save(comment);
  }
  public CommentEntity getCommentById(ObjectId id) {
    return commentRepository.findOneById(id);
  }
  public List<CommentEntity> getAllComments() {
    return commentRepository.findAll();
  }
  public void deleteAllComments() {
    commentRepository.deleteAll();
  }
  
}
