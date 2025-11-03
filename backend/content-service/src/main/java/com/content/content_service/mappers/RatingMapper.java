package com.content.content_service.mappers;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Component;

import com.astro.shared.grpc.Rating;
import com.content.content_service.dtos.RatingDTO.RatingCreateDTO;
import com.content.content_service.dtos.RatingDTO.RatingResponseDTO;
import com.content.content_service.models.RatingEntity;

@Component
public class RatingMapper {
    /**
     * Convert a RatingCreateDTO to a RatingEntity
     */
    public RatingEntity toEntity(RatingCreateDTO dto) {
        return RatingEntity.builder()
                .novelId(dto.getNovelId())
                .accountId(dto.getAccountId())
                .rating(dto.getRating())
                .build();
    }

    /**
     * Convert a RatingEntity to a RatingResponseDTO
     */
    public RatingResponseDTO toResponseDTO(RatingEntity entity) {
        return RatingResponseDTO.builder()
                .novelId(entity.getNovelId())
                .accountId(entity.getAccountId())
                .rating(entity.getRating())
                .build();
    }

    public List<Rating> toResponseDTOs(List<RatingEntity> ratings) {
        return ratings.stream()
                .map(rating -> Rating.newBuilder()
                        .setRatingId(rating.getRatingId())
                        .setNovelId(rating.getNovelId())
                        .setAccountId(rating.getAccountId())
                        .setRating(String.valueOf(rating.getRating()))
                        .build())
                .toList();
    }
}
