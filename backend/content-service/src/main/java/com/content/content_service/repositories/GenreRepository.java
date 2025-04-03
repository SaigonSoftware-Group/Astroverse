package com.content.content_service.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.GenreEntity;

public interface GenreRepository extends MongoRepository<GenreEntity, String> {

  GenreEntity findOneById(String id);

  Optional<GenreEntity> findByGenreId(String genreId);

  Optional<GenreEntity> findByNameIgnoreCase(String name);

  Optional<GenreEntity> findBySlug(String slug);

  Page<GenreEntity> findByIsActiveTrue(Pageable pageable);

  List<GenreEntity> findByIsActiveTrue();

  Page<GenreEntity> findByNameContainingIgnoreCase(String query, Pageable pageable);

  Optional<GenreEntity> findById(String id);
}
