package com.content.content_service.mappers;

import com.content.content_service.dtos.NovelDTO.NovelCreateDTO;
import com.content.content_service.dtos.NovelDTO.NovelResponseDTO;
import com.content.content_service.dtos.RecommendationDTO;
import com.content.content_service.dtos.NovelDTO.NovelBaseDTO;
import com.content.content_service.models.NovelEntity;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class NovelMapper {

    public NovelEntity toEntity(NovelCreateDTO dto) {
        return NovelEntity.builder()
                .title(dto.getTitle())
                .altTitle(dto.getAltTitle())
                .authorId(new ObjectId(dto.getAuthorId()))
                .description(dto.getDescription())
                .source(dto.getSource())
                .wordCount(0)
                .chapterCount( 0)
                .language(dto.getLanguage())
                .status(dto.getStatus())
                .targetAudience(dto.getTargetAudience())
                .publisher(dto.getPublisher())
                .coverArt(dto.getCoverArt())
                .publicationDate(dto.getPublicationDate())
                .build();
    }

    public NovelEntity updateEntityFromDTO(NovelBaseDTO dto, NovelEntity entity) {
        // Only update fields that are present in the DTO (not null)
        if (dto.getTitle() != null) {
            entity.setTitle(dto.getTitle());
        }
        
        if (dto.getAltTitle() != null) {
            entity.setAltTitle(dto.getAltTitle());
        }
        
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        
        if (dto.getSource() != null) {
            entity.setSource(dto.getSource());
        }
        
        if (dto.getWordCount() != null) {
            entity.setWordCount(dto.getWordCount());
        }
        
        if (dto.getChapterCount() != null) {
            entity.setChapterCount(dto.getChapterCount());
        }
        
        if (dto.getGenreList() != null) {
            entity.setGenreList(dto.getGenreList().stream()
                    .collect(Collectors.toList()));
        }
        
        if (dto.getTagList() != null) {
            entity.setTagList(dto.getTagList().stream()
                    .collect(Collectors.toList()));
        }
        
        if (dto.getLanguage() != null) {
            entity.setLanguage(dto.getLanguage());
        }
        
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        
        if (dto.getTargetAudience() != null) {
            entity.setTargetAudience(dto.getTargetAudience());
        }
        
        if (dto.getPublisher() != null) {
            entity.setPublisher(dto.getPublisher());
        }
        
        if (dto.getCoverArt() != null) {
            entity.setCoverArt(dto.getCoverArt());
        }
        
        if (dto.getPublicationDate() != null) {
            entity.setPublicationDate(dto.getPublicationDate());
        }
        
        return entity;
    }

    public NovelResponseDTO toResponseDTO(NovelEntity entity) {
        return NovelResponseDTO.builder()
                .id(entity.getId().toString())
                .novelId(entity.getNovelId())
                .title(entity.getTitle())
                .altTitle(entity.getAltTitle())
                .slug(entity.getSlug())
                .authorId(entity.getAuthorId().toString())
                .genreList(entity.getGenreList() != null ? entity.getGenreList().stream()
                        .collect(Collectors.toList()) : null)
                .tagList(entity.getTagList() != null ? entity.getTagList().stream()
                        .collect(Collectors.toList()) : null)
                .chapterList(entity.getChapterList() != null ? entity.getChapterList().stream()
                        .collect(Collectors.toList()) : null)
                .description(entity.getDescription())
                .source(entity.getSource())
                .wordCount(entity.getWordCount())
                .chapterCount(entity.getChapterCount())
                .ratingAverage(entity.getRatingAverage())
                .totalRating(entity.getTotalRating())
                .totalLikes(entity.getTotalLikes())
                .totalViews(entity.getTotalViews())
                .totalComments(entity.getTotalComments())
                .totalUpvotes(entity.getTotalUpvotes())
                .language(entity.getLanguage())
                .approved(entity.getApproved())
                .status(entity.getStatus())
                .targetAudience(entity.getTargetAudience())
                .publisher(entity.getPublisher())
                .coverArt(entity.getCoverArt())
                .publicationDate(entity.getPublicationDate())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public List<NovelResponseDTO> toResponseDTOList(List<NovelEntity> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    public List<RecommendationDTO> toRecommendationDTOList(List<NovelEntity> entities) {
        return entities.stream()
                .map(entity -> new RecommendationDTO(entity.getNovelId(), entity.getTitle(), entity.getRatingAverage()))
                .collect(Collectors.toList());
    }
}