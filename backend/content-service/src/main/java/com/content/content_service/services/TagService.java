package com.content.content_service.services;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.content.content_service.models.TagEntity;
import com.content.content_service.repositories.TagRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TagService {
  private final TagRepository tagRepository;

   public TagEntity createTag(TagEntity tag) {
        // Check for existing tag with same name
        if (tagRepository.findByNameIgnoreCase(tag.getName()).isPresent()) {
            // throw new DuplicateResourceException("Tag with name '" + tag.getName() + "' already exists");
            return null;
        }
        
        // Generate slug if not provided
        if (tag.getSlug() == null || tag.getSlug().isEmpty()) {
            tag.setSlug(generateSlug(tag.getName()));
        }
        
        tag.setCreated(new Date());
        tag.setUpdated(new Date());
        tag.setUsageCount(0);
        tag.setActive(true);
        
        log.info("Creating new tag: {}", tag.getName());
        return tagRepository.save(tag);
    }
    
    public TagEntity getTagById(ObjectId id) {
        return tagRepository.findById(id);
    }
    
    public Optional<TagEntity> getTagByName(String name) {
        return tagRepository.findByNameIgnoreCase(name);
    }
    
    public Optional<TagEntity> getTagBySlug(String slug) {
        return tagRepository.findBySlug(slug);
    }
    
    public Page<TagEntity> getAllTags(Pageable pageable) {
        return tagRepository.findAll(pageable);
    }
    
    public Page<TagEntity> getActiveTags(Pageable pageable) {
        return tagRepository.findByIsActiveTrue(pageable);
    }
    
    public TagEntity updateTag(ObjectId id, TagEntity tagDetails) {
        TagEntity tag = getTagById(id);
        
        // Check if name is being changed and if new name already exists
        if (!tag.getName().equalsIgnoreCase(tagDetails.getName()) && 
            tagRepository.findByNameIgnoreCase(tagDetails.getName()).isPresent()) {
            // throw new DuplicateResourceException("Tag with name '" + tagDetails.getName() + "' already exists");
            return tag;
        }
        
        tag.setName(tagDetails.getName());
        tag.setDescription(tagDetails.getDescription());
        
        // Update slug if name changed
        if (!tag.getName().equalsIgnoreCase(tagDetails.getName())) {
            tag.setSlug(generateSlug(tagDetails.getName()));
        }
        
        tag.setUpdated(new Date());
        
        log.info("Updating tag: {}", tag.getId());
        return tagRepository.save(tag);
    }
    
    public void deleteTag(ObjectId id) {
        TagEntity tag = getTagById(id);
        tagRepository.delete(tag);
        log.info("Deleted tag: {}", id);
    }
    
    public TagEntity softDeleteTag(ObjectId id) {
        TagEntity tag = getTagById(id);
        tag.setActive(false);
        tag.setUpdated(new Date());
        
        log.info("Soft deleted tag: {}", id);
        return tagRepository.save(tag);
    }
    
    public TagEntity incrementUsageCount(ObjectId id) {
        TagEntity tag = getTagById(id);
        tag.setUsageCount(tag.getUsageCount() + 1);
        
        log.info("Incremented usage count for tag: {}", tag.getName());
        return tagRepository.save(tag);
    }
    
    public TagEntity decrementUsageCount(ObjectId id) {
        TagEntity tag = getTagById(id);
        if (tag.getUsageCount() > 0) {
            tag.setUsageCount(tag.getUsageCount() - 1);
        }
        
        log.info("Decremented usage count for tag: {}", tag.getName());
        return tagRepository.save(tag);
    }
    
    public List<TagEntity> getPopularTags(int limit) {
        return tagRepository.findAllByOrderByUsageCountDesc(Pageable.ofSize(limit));
    }
    
    public Page<TagEntity> searchTagsByName(String query, Pageable pageable) {
        return tagRepository.findByNameContainingIgnoreCase(query, pageable);
    }
    
    public List<TagEntity> getTagsWithMinimumUsage(int threshold) {
        return tagRepository.findByUsageCountGreaterThanEqual(threshold);
    }
    
    public List<TagEntity> createTagsFromNames(List<String> tagNames) {
        List<TagEntity> tags = tagNames.stream()
            .map(name -> {
                Optional<TagEntity> existingTag = getTagByName(name);
                if (existingTag.isPresent()) {
                    TagEntity tag = existingTag.get();
                    tag.setUsageCount(tag.getUsageCount() + 1);
                    return tag;
                } else {
                    TagEntity newTag = TagEntity.builder()
                        .name(name)
                        .slug(generateSlug(name))
                        .usageCount(1)
                        .isActive(true)
                        .created(new Date())
                        .updated(new Date())
                        .build();
                    return newTag;
                }
            }).toList();
            
        return tagRepository.saveAll(tags);
    }
    
    private String generateSlug(String name) {
        // Convert to lowercase and replace spaces and special chars with hyphens
        return name.toLowerCase()
            .replaceAll("[^a-z0-9]", "-")
            .replaceAll("-{2,}", "-")
            .replaceAll("^-|-$", "");
    }
}
