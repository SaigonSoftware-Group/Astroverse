package com.content.content_service.repositories;

import com.content.content_service.models.RatingEntity;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface RatingRepository extends MongoRepository<RatingEntity, String> {
    Optional<RatingEntity> findByAccountIdAndNovelId(String accountId, String novelId);
    Optional<RatingEntity> findByRatingId(String ratingId);
    List<RatingEntity> findByNovelId(String novelId);

}
