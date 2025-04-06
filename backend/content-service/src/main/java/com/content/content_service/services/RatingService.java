package com.content.content_service.services;

import org.springframework.stereotype.Service;

import com.content.content_service.models.NovelEntity;
import com.content.content_service.models.RatingEntity;
import com.content.content_service.repositories.NovelRepository;
import com.content.content_service.repositories.RatingRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RatingService {
    private final RatingRepository ratingRepository;
    private final NovelRepository novelRepository;
    private final SequenceGeneratorServiceClient sequenceGeneratorService;

    public void rateNovel(String accountId, String novelId, int rating) {
        // Check if the user has already rated the novel
        RatingEntity existingRating = ratingRepository.findByAccountIdAndNovelId(accountId, novelId)
                .orElse(null);

        if (existingRating != null) {
            // Update the existing rating
            existingRating.setRating(rating);
            ratingRepository.save(existingRating);
        } else {
            // Create a new rating
            RatingEntity newRating = new RatingEntity();
            newRating.setRatingId(sequenceGeneratorService.generateSequence("rating"));
            newRating.setAccountId(accountId);
            newRating.setNovelId(novelId);
            newRating.setRating(rating);
            ratingRepository.save(newRating);

            // Update Account Rating List

        }
        // Update the average rating of the novel
        updateAverageRating(novelId);
    }
    private void updateAverageRating(String novelId) {
        NovelEntity novel = novelRepository.findOneByNovelId(novelId)
                .orElseThrow(() -> new RuntimeException("Novel not found"));
        // Calculate the new average rating
        float totalRating = 0;
        int ratingCount = 0;
        for (RatingEntity rating : ratingRepository.findByNovelId(novelId)) {
            totalRating += rating.getRating();
            ratingCount++;
        }
        float averageRating = ratingCount > 0 ? totalRating / ratingCount : 0;
        // Update the novel's average rating
        novel.setRatingAverage(averageRating);
        novel.setTotalRating(ratingCount);
        novelRepository.save(novel);
    }
    public void deleteRating(String accountId, String novelId) {
        // Check if the user has rated the novel
        RatingEntity existingRating = ratingRepository.findByAccountIdAndNovelId(accountId, novelId)
                .orElse(null);

        if (existingRating != null) {
            // Delete the rating
            ratingRepository.delete(existingRating);
            // Update the average rating of the novel
            updateAverageRating(novelId);
            // Delete from Account Rating List
            
        } else {
            log.warn("No rating found for account {} and novel {}", accountId, novelId);
        }
    }
}
