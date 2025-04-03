package com.content.content_service.services;

import com.content.content_service.dtos.RecommendationDTO;
import com.content.content_service.kafka.RecommendationKafkaClient;
import com.content.content_service.repositories.NovelRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class RecommendationService {
    
    private static final Logger logger = LoggerFactory.getLogger(RecommendationService.class);
    private final RecommendationKafkaClient kafkaClient;
    
    @Autowired
    public RecommendationService(RecommendationKafkaClient kafkaClient) {
        this.kafkaClient = kafkaClient;
    }
    
    public List<RecommendationDTO> getSimilarNovels(String novelTitle, int limit) {
        try {
            CompletableFuture<List<RecommendationDTO>> future = kafkaClient.getSimilarNovels(novelTitle, limit);
            return future.get(15, TimeUnit.SECONDS); // Wait with timeout
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            logger.error("Error getting similar novels: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
    public List<RecommendationDTO> getUserRecommendations(String userId, int limit) {
        try {
            CompletableFuture<List<RecommendationDTO>> future = kafkaClient.getUserRecommendations(userId, limit);
            return future.get(15, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            logger.error("Error getting user recommendations: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    public List<RecommendationDTO> getHybridRecommendations(String userId, String novelTitle, int limit) {
        try {
            CompletableFuture<List<RecommendationDTO>> future = kafkaClient.getHybridRecommendations(userId, novelTitle, limit);
            return future.get(15, TimeUnit.SECONDS);
        } catch (InterruptedException | ExecutionException | TimeoutException e) {
            logger.error("Error getting hybrid recommendations: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }
    
}