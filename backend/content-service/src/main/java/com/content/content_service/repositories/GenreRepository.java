package com.content.content_service.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.GenreEntity;

public interface GenreRepository extends MongoRepository<GenreEntity, String> {

  GenreEntity findOneById(String id);

}
