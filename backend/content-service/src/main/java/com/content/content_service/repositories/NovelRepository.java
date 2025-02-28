package com.content.content_service.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.NovelEntity;

public interface NovelRepository extends MongoRepository<NovelEntity, String> {
    NovelEntity findOneById(String id);
}

