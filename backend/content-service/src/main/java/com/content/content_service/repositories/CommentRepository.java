package com.content.content_service.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.CommentEntity;

public interface CommentRepository extends MongoRepository<CommentEntity, String> {
  CommentEntity findOneById(ObjectId id);
} 