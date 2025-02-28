package com.content.content_service.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.ChapterEntity;

public interface ChapterRepository extends MongoRepository<ChapterEntity, String> {
    ChapterEntity findOneById(String id);
}
