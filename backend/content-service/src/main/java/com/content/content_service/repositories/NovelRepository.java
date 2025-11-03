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

  Optional<NovelEntity> findOneByNovelId(String novelId);

  List<NovelEntity> findAll();

  Page<NovelEntity> findByApprovedTrue(Pageable pageable);

  // *** ADD THIS METHOD ***
  List<NovelEntity> findByNovelIdIn(List<String> novelIds);
  // **********************

  // Find novel methods
  @Query(value = "{ $or: [ { 'title': { $regex: ?0, $options: 'i' } }, { 'description': { $regex: ?1, $options: 'i' } } ] }")
  Page<NovelEntity> findByTitleContainingOrDescriptionContaining(String title, String description, Pageable pageable);

  Page<NovelEntity> findByGenreListContaining(String genreId, Pageable pageable);

  Page<NovelEntity> findByAuthorId(String authorId, Pageable pageable);

  @Query(value = "{}", sort = "{ 'totalViews': -1 }")
  List<NovelEntity> findAllSortedByViews(Pageable pageable);

  @Query(value = "{}", sort = "{ 'totalViews': -1 }")
  Page<NovelEntity> findTopByOrderByTotalViewsDesc(Pageable pageable);

  @Query(value = "{}", sort = "{ 'totalLikes': -1 }")
  List<NovelEntity> findAllSortedByLikes(Pageable pageable);

  @Query(value = "{}", sort = "{ 'totalLikes': -1 }")
  Page<NovelEntity> findTopByOrderByTotalLikesDesc(Pageable pageable);

  @Query(value = "{}", sort = "{ 'totalUpvotes': -1 }")
  List<NovelEntity> findAllSortedByUpvotes(Pageable pageable);

  @Query(value = "{}", sort = "{ 'totalUpvotes': -1 }")
  Page<NovelEntity> findTopByOrderByTotalUpvotesDesc(Pageable pageable);

  @Query(value = "{}", sort = "{ 'totalFollow': -1 }")
  List<NovelEntity> findAllSortedByFollows(Pageable pageable);

  @Query(value = "{}", sort = "{ 'totalFollow': -1 }")
  Page<NovelEntity> findTopByOrderByTotalFollowDesc(Pageable pageable);


  // Recent update novels method
  Page<NovelEntity> findTopByOrderByUpdatedDesc(PageRequest pageRequest);

  // Hot novels methods
  Page<NovelEntity> findTopByOrderByViewsTodayDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByViewsThisWeekDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByViewsThisMonthDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByViewsThisYearDesc(PageRequest pageRequest);

  // Top novels methods
  Page<NovelEntity> findTopByOrderByRatingAverageDesc(PageRequest pageRequest);

  // Page<NovelEntity> findTopByOrderByTotalLikesDesc(PageRequest pageRequest);

  // Page<NovelEntity> findTopByOrderByTotalViewsDesc(PageRequest pageRequest);

  Page<NovelEntity> findTopByOrderByTotalUpvotesDesc(PageRequest pageRequest);

  @Query(value = "{}", sort = "{ totalViews: -1 }", fields = "{ }")
  List<NovelEntity> findTop100ByOrderByTotalViewsDesc(Pageable pageable);

  // Reset methods (using @Query with MongoDB update operations)
  @Query(value = "{}", fields = "{ 'viewsToday' : 0 }")
  void resetAllDailyViewCounts();

  @Query(value = "{}", fields = "{ 'viewsThisWeek' : 0 }")
  void resetAllWeeklyViewCounts();

  @Query(value = "{}", fields = "{ 'viewsThisMonth' : 0 }")
  void resetAllMonthlyViewCounts();

  @Query(value = "{}", fields = "{ 'viewsThisYear' : 0 }")
  void resetAllYearlyViewCounts();

  boolean existsByTitleAndAuthorId(String title, String authorId);
}

