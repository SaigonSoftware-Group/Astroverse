package com.content.content_service.repositories;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.content.content_service.models.ChapterEntity;

public interface ChapterRepository extends MongoRepository<ChapterEntity, String> {
    Optional<ChapterEntity> findById(ObjectId id);

    List<ChapterEntity> findByNovelIdOrderByChapterNumberAsc(ObjectId novelId);

    List<ChapterEntity> findByNovelIdAndStatusOrderByChapterNumberAsc(ObjectId novelId, String status);

    List<ChapterEntity> findByTitleContainingIgnoreCase(String title);

    List<ChapterEntity> findByStatusOrderByViewCountDesc(String status);

    // Get the latest chapter for a novel
    ChapterEntity findFirstByNovelIdOrderByChapterNumberDesc(ObjectId novelId);

    // Get the first chapter for a novel
    ChapterEntity findFirstByNovelIdOrderByChapterNumberAsc(ObjectId novelId);
    Void deleteByNovelId(ObjectId novelId);
}
