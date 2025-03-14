<<<<<<< HEAD
package com.content.content_service.repositories;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.content.content_service.models.NovelEntity;

public interface NovelRepository extends MongoRepository<NovelEntity, ObjectId> {
  Optional<NovelEntity> findOneById(String id);

  List<NovelEntity> findAll();

  // Find novel methods
  List<NovelEntity> findByTitleContainingOrDescriptionContaining(String title, String description);

  List<NovelEntity> findByGenreListContaining(String genreId);

  List<NovelEntity> findByAuthorId(String authorId);

  List<NovelEntity> findTop10ByOrderByTotalViewsDesc();

  // Recent update novels method
  List<NovelEntity> findTopByOrderByUpdatedDesc(PageRequest pageRequest);

  // Hot novels methods
  Page<NovelEntity> findTopByOrderByViewsTodayDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByViewsThisWeekDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByViewsThisMonthDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByViewsThisYearDesc(PageRequest pageRequest);

  // Top novels methods
  Page<NovelEntity> findTopByOrderByRatingAverageDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByTotalLikesDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByTotalViewsDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByTotalUpvotesDesc(PageRequest pageRequest);

  // Reset methods (using @Query with MongoDB update operations)
  @Query(value = "{}", fields = "{ 'viewsToday' : 0 }")
  void resetAllDailyViewCounts();

  @Query(value = "{}", fields = "{ 'viewsThisWeek' : 0 }")
  void resetAllWeeklyViewCounts();

  @Query(value = "{}", fields = "{ 'viewsThisMonth' : 0 }")
  void resetAllMonthlyViewCounts();

  @Query(value = "{}", fields = "{ 'viewsThisYear' : 0 }")
  void resetAllYearlyViewCounts();

  boolean existsByTitleAndAuthorId(String title, ObjectId authorId);
}
=======
package com.content.content_service.repositories;

import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.content.content_service.models.NovelEntity;

public interface NovelRepository extends MongoRepository<NovelEntity, ObjectId> {
  Optional<NovelEntity> findOneById(String id);

  List<NovelEntity> findAll();

  // Find novel methods
  List<NovelEntity> findByTitleContainingOrDescriptionContaining(String title, String description);

  Page<NovelEntity> findByGenreListContaining(ObjectId genreId, Pageable pageable);

  Page<NovelEntity> findByAuthorId(ObjectId authorId, Pageable pageable);

  Page<NovelEntity> findTopByOrderByTotalViewsDesc(Pageable pageable);

  // Recent update novels method
  Page<NovelEntity> findTopByOrderByUpdatedDesc(PageRequest pageRequest);

  // Hot novels methods
  Page<NovelEntity> findTopByOrderByViewsTodayDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByViewsThisWeekDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByViewsThisMonthDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByViewsThisYearDesc(PageRequest pageRequest);

  // Top novels methods
  Page<NovelEntity> findTopByOrderByRatingAverageDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByTotalLikesDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByTotalViewsDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByTotalUpvotesDesc(PageRequest pageRequest);

  // Reset methods (using @Query with MongoDB update operations)
  @Query(value = "{}", fields = "{ 'viewsToday' : 0 }")
  void resetAllDailyViewCounts();

  @Query(value = "{}", fields = "{ 'viewsThisWeek' : 0 }")
  void resetAllWeeklyViewCounts();

  @Query(value = "{}", fields = "{ 'viewsThisMonth' : 0 }")
  void resetAllMonthlyViewCounts();

  @Query(value = "{}", fields = "{ 'viewsThisYear' : 0 }")
  void resetAllYearlyViewCounts();

  boolean existsByTitleAndAuthorId(String title, ObjectId authorId);
}
>>>>>>> feat/be/VERSE-4
