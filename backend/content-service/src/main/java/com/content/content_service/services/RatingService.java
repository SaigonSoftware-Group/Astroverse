package com.content.content_service.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.astro.shared.grpc.Rating;
import com.astro.shared.grpc.RatingsResponse;
import com.content.content_service.dtos.RatingDTO.RatingCreateDTO;
import com.content.content_service.dtos.RatingDTO.RatingDeleteDTO;
import com.content.content_service.dtos.RatingDTO.RatingResponseDTO;
import com.content.content_service.mappers.RatingMapper;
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
    private final ContentToAccountServiceClient contentToAccountService;
    private final RatingMapper ratingMapper;

    public RatingResponseDTO rateNovel(RatingCreateDTO ratingCreateDTO) {
        // Check if the user has already rated the novel
        RatingEntity existingRating = ratingRepository
                .findByAccountIdAndNovelId(ratingCreateDTO.getAccountId(), ratingCreateDTO.getNovelId())
                .orElse(null);

        if (existingRating != null) {
            // Update the existing rating
            existingRating.setRating(ratingCreateDTO.getRating());
            ratingRepository.save(existingRating);
            refreshAverageRating(ratingCreateDTO.getNovelId(), existingRating.getRating(), ratingCreateDTO.getRating());
        } else {
            // Create a new rating
            RatingEntity newRating = new RatingEntity();
            newRating.setRatingId(sequenceGeneratorService.generateSequence("rating"));
            newRating.setAccountId(ratingCreateDTO.getAccountId());
            newRating.setNovelId(ratingCreateDTO.getNovelId());
            newRating.setRating(ratingCreateDTO.getRating());
            ratingRepository.save(newRating);

            // Update Account Rating List
            Boolean success = contentToAccountService.addRatingToAccount(ratingCreateDTO.getAccountId(),
                    newRating.getRatingId());
            log.info("Added rating {} for account {}", newRating.getRatingId(), ratingCreateDTO.getAccountId());
            updateAverageRating(ratingCreateDTO.getNovelId(), ratingCreateDTO.getRating());
        }
        // Update the average rating of the novel
        // updateAverageRating(ratingCreateDTO.getNovelId());

        // Return the response
        return ratingMapper.toResponseDTO(
                ratingRepository.findByAccountIdAndNovelId(ratingCreateDTO.getAccountId(), ratingCreateDTO.getNovelId())
                        .orElseThrow(() -> new RuntimeException("Rating not found")));

    }

    private void updateAverageRating(String novelId, float rating) {
        NovelEntity novel = novelRepository.findOneByNovelId(novelId)
                .orElseThrow(() -> new RuntimeException("Novel not found"));
        // Calculate the new average rating
        float totalRating = novel.getTotalRating() * novel.getRatingAverage();
        int ratingCount = novel.getTotalRating();
        totalRating += rating;
        ratingCount++;
        float averageRating = totalRating / ratingCount;
        // Update the novel's average rating
        novel.setRatingAverage(averageRating);
        novel.setTotalRating(ratingCount);
        novelRepository.save(novel);
    }

    private void refreshAverageRating(String novelId, float oldRating, float newRating) {
        NovelEntity novel = novelRepository.findOneByNovelId(novelId)
                .orElseThrow(() -> new RuntimeException("Novel not found"));
        // Calculate the new average rating
        float totalRating = novel.getTotalRating() * novel.getRatingAverage();
        int ratingCount = novel.getTotalRating();
        totalRating = totalRating - oldRating + newRating;
        float averageRating = totalRating / ratingCount;
        // Update the novel's average rating
        novel.setRatingAverage(averageRating);
        novelRepository.save(novel);
    }

    private void updateAverageRating(String novelId) {
        NovelEntity novel = novelRepository.findOneByNovelId(novelId)
                .orElseThrow(() -> new RuntimeException("Novel not found"));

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

    public void deleteRating(RatingDeleteDTO ratingDeleteDTO) {
        // Check if the user has rated the novel
        RatingEntity existingRating = ratingRepository
                .findByAccountIdAndNovelId(ratingDeleteDTO.getAccountId(), ratingDeleteDTO.getNovelId())
                .orElse(null);

        if (existingRating != null) {
            // Delete the rating
            ratingRepository.delete(existingRating);
            // Update the average rating of the novel
            updateAverageRating(ratingDeleteDTO.getNovelId());
            // Delete from Account Rating List
            Boolean success = contentToAccountService.deleteRatingFromAccount(ratingDeleteDTO.getAccountId(),
                    existingRating.getRatingId());
            log.info("Deleted rating {} for account {}", existingRating.getRatingId(), ratingDeleteDTO.getAccountId());
        }
    }

    public List<Rating> getRatingsByRatingIds(com.astro.shared.grpc.RatingsRequest requests) {
        log.info("Getting rating for novel with ID: {}", requests);
        List<RatingEntity> ratings = ratingRepository.findByRatingIdIn(requests.getRatingIdsList());
        List<Rating> ratingResponses = ratingMapper.toResponseDTOs(ratings);
        return ratingResponses;
    }
}