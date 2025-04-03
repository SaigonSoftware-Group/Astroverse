package com.content.content_service.mappers;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Component;

import com.content.content_service.dtos.ChapterDTO.ChapterBaseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterCreateDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterResponseDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterSummaryDTO;
import com.content.content_service.models.ChapterEntity;

@Component
public class ChapterMapper {

    public ChapterEntity toEntity(ChapterCreateDTO dto) {
        return ChapterEntity.builder()
                .novelId(new ObjectId(dto.getNovelId()))
                .title(dto.getTitle())
                .altTitle(dto.getAltTitle())
                .content(dto.getContent())
                .chapterNumber(dto.getChapterNumber())
                .status(dto.getStatus())
                .isPremium(dto.getIsPremium() != null ? dto.getIsPremium() : false)
                .build();
    }

    public void updateEntityFromDTO(ChapterBaseDTO dto, ChapterEntity entity) {
        if (dto.getTitle() != null) {
            entity.setTitle(dto.getTitle());
        }
        
        if (dto.getAltTitle() != null) {
            entity.setAltTitle(dto.getAltTitle());
        }
        
        if (dto.getContent() != null) {
            entity.setContent(dto.getContent());
        }
        
        if (dto.getChapterNumber() != null) {
            entity.setChapterNumber(dto.getChapterNumber());
        }
        
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        
        if (dto.getIsPremium() != null) {
            entity.setPremium(dto.getIsPremium());
        }
    }

    public ChapterResponseDTO toResponseDTO(ChapterEntity entity) {
        return ChapterResponseDTO.builder()
                .id(entity.getId().toString())
                .chapterId(entity.getChapterId())
                .novelId(entity.getNovelId().toString())
                .title(entity.getTitle())
                .altTitle(entity.getAltTitle())
                .content(entity.getContent())
                .chapterNumber(entity.getChapterNumber())
                .wordCount(entity.getWordCount())
                .status(entity.getStatus())
                .viewCount(entity.getViewCount())
                .isPremium(entity.isPremium())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public ChapterSummaryDTO toSummaryDTO(ChapterEntity entity) {
        return ChapterSummaryDTO.builder()
                .id(entity.getId().toString())
                .novelId(entity.getNovelId().toString())
                .title(entity.getTitle())
                .altTitle(entity.getAltTitle())
                .chapterNumber(entity.getChapterNumber())
                .wordCount(entity.getWordCount())
                .status(entity.getStatus())
                .viewCount(entity.getViewCount())
                .isPremium(entity.isPremium())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }
}