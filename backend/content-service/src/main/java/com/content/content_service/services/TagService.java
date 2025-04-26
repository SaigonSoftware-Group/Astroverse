package com.content.content_service.services;

import java.text.Normalizer;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.content.content_service.dtos.TagDTO.TagBaseDTO;
import com.content.content_service.dtos.TagDTO.TagCreateDTO;
import com.content.content_service.dtos.TagDTO.TagResponseDTO;
import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.exceptions.ValidationException;
import com.content.content_service.exceptions.DuplicateResourceException;
import com.content.content_service.mappers.TagMapper;
import com.content.content_service.models.TagEntity;
import com.content.content_service.repositories.TagRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TagService {
    private final TagRepository tagRepository;
    private final TagMapper tagMapper;
    private final SequenceGeneratorServiceClient sequenceGeneratorService;

    public TagResponseDTO createTag(TagCreateDTO dto) {
        if (dto == null) {
            throw new ValidationException("Tag cannot be null");
        }

        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new ValidationException("Tag name cannot be empty");
        }

        // Check for existing tag with same name
        if (tagRepository.findByNameIgnoreCase(dto.getName()).isPresent()) {
            throw new DuplicateResourceException("Tag", "name", dto.getName());
        }

        TagEntity tag = tagMapper.toEntity(dto);
        tag.setTagId(sequenceGeneratorService.generateSequence("tag"));
        
        // Generate slug
        tag.setSlug(generateSlug(tag.getName()));
        
        // Set metadata
        tag.setCreated(new Date());
        tag.setUpdated(new Date());
        tag.setUsageCount(0);
        tag.setActive(dto.getIsActive() != null ? dto.getIsActive() : true);

        log.info("Creating new tag: {}", tag.getName());
        TagEntity savedTag = tagRepository.save(tag);
        return tagMapper.toResponseDTO(savedTag);
    }

    public TagResponseDTO getTagById(String id) {
            if (id == null) {
                throw new ValidationException("Tag ID cannot be empty");
            }
    
            TagEntity tag = tagRepository.findByTagId(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));

        return tagMapper.toResponseDTO(tag);
    }

    public TagResponseDTO getTagByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Tag name cannot be empty");
        }

        TagEntity tag = tagRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "name", name));
                
        return tagMapper.toResponseDTO(tag);
    }

    public TagResponseDTO getTagBySlug(String slug) {
        if (slug == null || slug.trim().isEmpty()) {
            throw new ValidationException("Tag slug cannot be empty");
        }

        TagEntity tag = tagRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "slug", slug));
                
        return tagMapper.toResponseDTO(tag);
    }

    public Page<TagResponseDTO> getAllTags(Pageable pageable) {
        if (pageable == null) {
            throw new ValidationException("Pageable cannot be null");
        }

        return tagRepository.findAll(pageable).map(tagMapper::toResponseDTO);
    }

    public Page<TagResponseDTO> getActiveTags(Pageable pageable) {
        if (pageable == null) {
            throw new ValidationException("Pageable cannot be null");
        }

        return tagRepository.findByIsActiveTrue(pageable).map(tagMapper::toResponseDTO);
    }
    
    public List<TagResponseDTO> getAllTags() {
        return tagRepository.findAll().stream()
            .map(tagMapper::toResponseDTO)
            .collect(Collectors.toList());
    }
    
    public List<TagResponseDTO> getActiveTags() {
        return tagRepository.findByIsActiveTrue().stream()
            .map(tagMapper::toResponseDTO)
            .collect(Collectors.toList());
    }

    public TagResponseDTO updateTag(String id, TagBaseDTO dto) {
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Tag ID cannot be empty");
        }
    
        if (dto == null) {
            throw new ValidationException("Tag details cannot be null");
        }
    
        TagEntity tag = tagRepository.findByTagId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));
    
        // Check if name is being changed and if new name already exists
        if (dto.getName() != null && !dto.getName().trim().isEmpty() && 
            !tag.getName().equalsIgnoreCase(dto.getName()) &&
            tagRepository.findByNameIgnoreCase(dto.getName()).isPresent()) {
            throw new DuplicateResourceException("Tag", "name", dto.getName());
        }
    
        // Update fields from DTO
        tagMapper.updateEntityFromDTO(dto, tag);
        
        // Update slug if name changed
        if (dto.getName() != null && !dto.getName().trim().isEmpty() && 
            !tag.getName().equalsIgnoreCase(dto.getName())) {
            tag.setSlug(generateSlug(dto.getName()));
        }
    
        tag.setUpdated(new Date());
    
        log.info("Updating tag: {}", tag.getId());
        TagEntity updatedTag = tagRepository.save(tag);
        return tagMapper.toResponseDTO(updatedTag);
    }

    public TagResponseDTO softDeleteTag(String id) {
        if (id == null) {
            throw new ValidationException("Tag ID cannot be null");
        }

        TagEntity tag = tagRepository.findByTagId(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));
        tag.setActive(false);
        tag.setUpdated(new Date());

        log.info("Soft deleted tag: {}", id);
        return tagMapper.toResponseDTO(tagRepository.save(tag));
    }

    public TagEntity deleteTag(String id){
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("Tag ID cannot be empty");
        }

        TagEntity tag = tagRepository.findByTagId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));

        log.info("Deleting tag: {}", id);
        tagRepository.delete(tag);
        return tag;
    }

    public TagResponseDTO incrementUsageCount(String id) {
        if (id == null) {
            throw new ValidationException("Tag ID cannot be null");
        }
        TagEntity tag = tagRepository.findByTagId(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));
        tag.setUsageCount(tag.getUsageCount() + 1);

        log.info("Incremented usage count for tag: {}", tag.getName());
        return tagMapper.toResponseDTO(tagRepository.save(tag));
    }

    public TagResponseDTO decrementUsageCount(String id) {
        if (id == null) {
            throw new ValidationException("Tag ID cannot be null");
        }
        TagEntity tag = tagRepository.findByTagId(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Tag", "id", id));
        if (tag.getUsageCount() > 0) {
            tag.setUsageCount(tag.getUsageCount() - 1);
        }

        log.info("Decremented usage count for tag: {}", tag.getName());
        return tagMapper.toResponseDTO(tagRepository.save(tag));
    }

    public List<TagResponseDTO> getPopularTags(int limit) {
        if (limit <= 0) {
            throw new ValidationException("Limit must be greater than zero");
        }
        List<TagEntity> tags = tagRepository.findAllByOrderByUsageCountDesc(Pageable.ofSize(limit));
        return tags.stream().map(tagMapper::toResponseDTO).collect(Collectors.toList());
    }

    public Page<TagResponseDTO> searchTagsByName(String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            throw new ValidationException("Search query cannot be empty");
        }

        if (pageable == null) {
            throw new ValidationException("Pageable cannot be null");
        }
        Page<TagEntity> tags = tagRepository.findByNameContainingIgnoreCase(query, pageable);
        return tags.map(tagMapper::toResponseDTO);
    }

    public List<TagResponseDTO> getTagsWithMinimumUsage(int threshold) {
        if (threshold < 0) {
            throw new ValidationException("Usage threshold cannot be negative");
        }
        List<TagEntity> tags = tagRepository.findByUsageCountGreaterThanEqual(threshold);
        return tags.stream().map(tagMapper::toResponseDTO).collect(Collectors.toList());
    }

    public List<TagResponseDTO> createTagsFromNames(List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            throw new ValidationException("Tag names list cannot be empty");
        }

        List<TagEntity> tags = tagNames.stream()
                .map(name -> {
                    if (name == null || name.trim().isEmpty()) {
                        throw new ValidationException("Tag name cannot be empty");
                    }
                    Optional<TagEntity> existingTag = tagRepository.findByNameIgnoreCase(name);

                    if (existingTag.isPresent()) {
                        TagEntity tag = existingTag.get();
                        tag.setUsageCount(tag.getUsageCount() + 1);
                        return tag;
                    } else {
                        TagEntity newTag = TagEntity.builder()
                                .name(name)
                                .tagId(sequenceGeneratorService.generateSequence("tag"))
                                .slug(generateSlug(name))
                                .usageCount(1)
                                .isActive(true)
                                .created(new Date())
                                .updated(new Date())
                                .build();
                        return newTag;
                    }
                }).toList();
        tagRepository.saveAll(tags);
        return tags.stream().map(tagMapper::toResponseDTO).collect(Collectors.toList());
    }

  public static String generateSlug(String name) {
    if (name == null) {
      return ""; // Handle null input
    }

    String slug = name;

    // 1. Normalize the string to decompose characters (e.g., é -> e + ´)
    // NFD is suitable for decomposing most standard diacritics.
    slug = Normalizer.normalize(slug, Normalizer.Form.NFD);

    // 2. Remove combining diacritical marks (Unicode property \p{M})
    // This handles characters like é, à, ü, etc., after normalization.
    slug = slug.replaceAll("\\p{M}", "");

    // 3. Convert to lowercase (using Locale.ENGLISH for consistent a-z range)
    slug = slug.toLowerCase(Locale.ENGLISH);

    // 4. **ADD EXPLICIT REPLACEMENT FOR VIETNAMESE 'đ'**
    // This is needed because 'đ' is not a base character + combining mark
    // that NFD handles in a way suitable for simple \p{M} removal.
    slug = slug.replaceAll("đ", "d"); // Handles lowercase 'đ' after step 3

    // 5. Replace characters that are not a-z, 0-9, or whitespace with hyphens
    // Note: We kept spaces temporarily to handle trimming and multiple spaces.
    slug = slug.replaceAll("[^a-z0-9\\s]", "-");

    // 6. Trim leading/trailing whitespace
    slug = slug.trim();

    // 7. Replace sequences of whitespace with a single hyphen
    slug = slug.replaceAll("\\s+", "-");

    // 8. Replace multiple hyphens with a single hyphen
    slug = slug.replaceAll("-{2,}", "-");

    // 9. Remove leading and trailing hyphens
    slug = slug.replaceAll("^-|-$", "");

    return slug;
  }
}
