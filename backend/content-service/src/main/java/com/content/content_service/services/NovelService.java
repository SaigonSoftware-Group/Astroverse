package com.content.content_service.services;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.content.content_service.models.NovelEntity;
import com.content.content_service.repositories.NovelRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NovelService {
  private final NovelRepository novelRepository;

  // Author operations//
  public NovelEntity createNovel(NovelEntity novel) {
    novel.setCreated(new Date());
    novel.setUpdated(new Date());
    return novelRepository.save(novel);
  }

  public NovelEntity updateNovel(String id, NovelEntity updatedNovel) {
    NovelEntity existing = getNovelById(id);
    if (existing != null) {
      updatedNovel.setId(new ObjectId(id));
      updatedNovel.setUpdated(new Date());
      return novelRepository.save(updatedNovel);
    }
    return null;
  }

  //User operations //
  public NovelEntity getNovelById(String id) {
    return novelRepository.findOneById(id);
  }
  // Search and discovery
  public List<NovelEntity> getAllNovels() {
    return novelRepository.findAll();
  }
  // Pagination
  public Page<NovelEntity> getNovelsPaginated(Pageable pageable) {
    return novelRepository.findAll(pageable);
  }

  public List<NovelEntity> searchNovels(String keyword) {
    return novelRepository.findByTitleContainingOrDescriptionContaining(keyword, keyword);
  }

  public List<NovelEntity> getNovelsByGenre(String genreId) {
    return novelRepository.findByGenreListContaining(genreId);
  }

  public List<NovelEntity> getNovelsByAuthor(String authorId) {
    return novelRepository.findByAuthorId(authorId);
  }
  public List<NovelEntity> getRecentUpdates(int limit) {
    return novelRepository.findTopByOrderByUpdatedDesc(PageRequest.of(0, limit));
  }
  // Trending and popularity
  public List<NovelEntity> getTrendingNovels() {
    return novelRepository.findTop10ByOrderByTotalViewsDesc();
  }

  // Get hot novels by day
  public Page<NovelEntity> getHotNovelsByDay(int limit) {
    return novelRepository.findTopByOrderByViewsTodayDesc(PageRequest.of(0, limit));
  }

  // Get hot novels by week
  public Page<NovelEntity> getHotNovelsByWeek(int limit) {
    return novelRepository.findTopByOrderByViewsThisWeekDesc(PageRequest.of(0, limit));
  }

  // Get hot novels by year
  public Page<NovelEntity> getHotNovelsByYear(int limit) {
    return novelRepository.findTopByOrderByViewsThisYearDesc(PageRequest.of(0, limit));
  }

  // Get top novels by rating
  public Page<NovelEntity> getTopNovelsByRating(int limit) {
    return novelRepository.findTopByOrderByRatingAverageDesc(PageRequest.of(0, limit));
  }

  // Get top novels by likes
  public Page<NovelEntity> getTopNovelsByLikes(int limit) {
    return novelRepository.findTopByOrderByTotalLikesDesc(PageRequest.of(0, limit));
  }

  // Get top novels by views
  public Page<NovelEntity> getTopNovelsByViews(int limit) {
    return novelRepository.findTopByOrderByTotalViewsDesc(PageRequest.of(0, limit));
  }

  // Get top novels by upvotes
  public Page<NovelEntity> getTopNovelsByUpvotes(int limit) {
    return novelRepository.findTopByOrderByTotalUpvotesDesc(PageRequest.of(0, limit));
  }
  // Method to increment view count and update time-based counters
  public NovelEntity incrementViewCount(String id) {
    NovelEntity novel = getNovelById(id);
    if (novel != null) {
      novel.setTotalViews(novel.getTotalViews() + 1);
      novel.setViewsToday(novel.getViewsToday() + 1);
      novel.setViewsThisWeek(novel.getViewsThisWeek() + 1);
      novel.setViewsThisMonth(novel.getViewsThisMonth() + 1);
      novel.setViewsThisYear(novel.getViewsThisYear() + 1);
      return novelRepository.save(novel);
    }
    return null;
  }

  @Scheduled(cron = "0 0 0 * * *") // Runs at midnight
  public void resetDailyCounters() {
    novelRepository.resetAllDailyViewCounts();
  }

  @Scheduled(cron = "0 0 0 * * MON") // Runs at midnight on Monday
  public void resetWeeklyCounters() {
    novelRepository.resetAllWeeklyViewCounts();
  }
  @Scheduled(cron = "0 0 0 1 * *") // Runs at midnight on the 1st day of each month
  public void resetMonthlyCounters() {
    novelRepository.resetAllMonthlyViewCounts();
  }
  @Scheduled(cron = "0 0 0 1 1 *") // Runs at midnight on January 1st (New Year)
  public void resetYearlyCounters() {
    novelRepository.resetAllYearlyViewCounts();
  }

  // Admin operations
  public boolean deleteNovel(String id) {
    NovelEntity story = getNovelById(id);
    if (story != null) {
      novelRepository.delete(story);
      return true;
    }
    return false;
  }

  public void deleteAllNovels() {
    novelRepository.deleteAll();
  }

}
