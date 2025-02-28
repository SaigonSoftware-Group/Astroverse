package com.content.content_service.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.TagEntity;

public interface TagRepository extends MongoRepository<TagEntity, String>{

  TagEntity findOneById(String id);

}
