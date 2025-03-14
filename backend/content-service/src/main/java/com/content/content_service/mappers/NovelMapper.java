<<<<<<< HEAD
package com.content.content_service.mappers;

import com.content.content_service.dtos.NovelDTO.NovelCreateDTO;
import com.content.content_service.dtos.NovelDTO.NovelResponseDTO;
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
                .genreList(dto.getGenreList() != null ? dto.getGenreList().stream()
                        .map(ObjectId::new).collect(Collectors.toList()) : null)
                .tagList(dto.getTagList() != null ? dto.getTagList().stream()
                        .map(ObjectId::new).collect(Collectors.toList()) : null)
                .description(dto.getDescription())
                .source(dto.getSource())
                .wordCount(dto.getWordCount() != null ? dto.getWordCount() : 0)
                .chapterCount(dto.getChapterCount() != null ? dto.getChapterCount() : 0)
                .language(dto.getLanguage())
                .status(dto.getStatus())
                .targetAudience(dto.getTargetAudience())
                .publisher(dto.getPublisher())
                .coverArt(dto.getCoverArt())
                .publicationDate(dto.getPublicationDate())
                .build();
    }

    public NovelEntity updateEntityFromDTO(NovelEntity entity, NovelBaseDTO dto) {
        entity.setTitle(dto.getTitle());
        entity.setAltTitle(dto.getAltTitle());
        entity.setDescription(dto.getDescription());
        entity.setSource(dto.getSource());
        entity.setWordCount(dto.getWordCount() != null ? dto.getWordCount() : entity.getWordCount());
        entity.setChapterCount(dto.getChapterCount() != null ? dto.getChapterCount() : entity.getChapterCount());
        
        if (dto.getGenreList() != null) {
            entity.setGenreList(dto.getGenreList().stream()
                    .map(ObjectId::new).collect(Collectors.toList()));
        }
        
        if (dto.getTagList() != null) {
            entity.setTagList(dto.getTagList().stream()
                    .map(ObjectId::new).collect(Collectors.toList()));
        }
        
        entity.setLanguage(dto.getLanguage());
        entity.setStatus(dto.getStatus());
        entity.setTargetAudience(dto.getTargetAudience());
        entity.setPublisher(dto.getPublisher());
        entity.setCoverArt(dto.getCoverArt());
        entity.setPublicationDate(dto.getPublicationDate());
        
        return entity;
    }

    public NovelResponseDTO toResponseDTO(NovelEntity entity) {
        return NovelResponseDTO.builder()
                .id(entity.getId().toString())
                .title(entity.getTitle())
                .altTitle(entity.getAltTitle())
                .slug(entity.getSlug())
                .authorId(entity.getAuthorId().toString())
                .genreList(entity.getGenreList() != null ? entity.getGenreList().stream()
                        .map(ObjectId::toString).collect(Collectors.toList()) : null)
                .tagList(entity.getTagList() != null ? entity.getTagList().stream()
                        .map(ObjectId::toString).collect(Collectors.toList()) : null)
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
=======
package com.content.content_service.mappers;

import com.content.content_service.dtos.NovelDTO.NovelCreateDTO;
import com.content.content_service.dtos.NovelDTO.NovelResponseDTO;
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
                .wordCount(dto.getWordCount() != null ? dto.getWordCount() : 0)
                .chapterCount(dto.getChapterCount() != null ? dto.getChapterCount() : 0)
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
                    .map(ObjectId::new)
                    .collect(Collectors.toList()));
        }
        
        if (dto.getTagList() != null) {
            entity.setTagList(dto.getTagList().stream()
                    .map(ObjectId::new)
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
                .title(entity.getTitle())
                .altTitle(entity.getAltTitle())
                .slug(entity.getSlug())
                .authorId(entity.getAuthorId().toString())
                .genreList(entity.getGenreList() != null ? entity.getGenreList().stream()
                        .map(ObjectId::toString).collect(Collectors.toList()) : null)
                .tagList(entity.getTagList() != null ? entity.getTagList().stream()
                        .map(ObjectId::toString).collect(Collectors.toList()) : null)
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
>>>>>>> feat/be/VERSE-4
}