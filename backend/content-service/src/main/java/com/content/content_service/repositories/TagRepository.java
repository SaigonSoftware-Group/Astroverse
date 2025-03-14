<<<<<<< HEAD
package com.content.content_service.repositories;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.TagEntity;

public interface TagRepository extends MongoRepository<TagEntity, String> {

  Optional<TagEntity> findById(ObjectId id);

  Optional<TagEntity> findByNameIgnoreCase(String name);

  Optional<TagEntity> findBySlug(String slug);

  Page<TagEntity> findByIsActiveTrue(Pageable pageable);

  Page<TagEntity> findByNameContainingIgnoreCase(String query, Pageable pageable);

  List<TagEntity> findAllByOrderByUsageCountDesc(Pageable pageable);

  List<TagEntity> findByUsageCountGreaterThanEqual(int threshold);

}
=======
package com.content.content_service.repositories;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.TagEntity;

public interface TagRepository extends MongoRepository<TagEntity, String> {

  Optional<TagEntity> findById(ObjectId id);

  Optional<TagEntity> findByNameIgnoreCase(String name);

  Optional<TagEntity> findBySlug(String slug);

  Page<TagEntity> findByNameContainingIgnoreCase(String query, Pageable pageable);

  List<TagEntity> findAllByOrderByUsageCountDesc(Pageable pageable);

  List<TagEntity> findByUsageCountGreaterThanEqual(int threshold);

  Page<TagEntity> findByIsActiveTrue(Pageable pageable);

  Optional<TagEntity> findByIsActiveTrue();

}
>>>>>>> feat/be/VERSE-4
