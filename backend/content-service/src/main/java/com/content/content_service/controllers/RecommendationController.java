package com.content.content_service.controllers;

import com.content.content_service.dtos.RecommendationDTO;
import com.content.content_service.responses.ApiResponse;
import com.content.content_service.services.RecommendationService;
import com.content.content_service.services.NovelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recommendations")
@RequiredArgsConstructor
@Tag(name = "Recommendations", description = "Recommendation endpoints")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final NovelService novelService;
    
    @GetMapping("/similar")
    @Operation(summary = "Get similar novels", description = "Returns novels similar to the specified novel")
    public ResponseEntity<ApiResponse<List<RecommendationDTO>>> getSimilarNovels(
            @Parameter(description = "Novel ID", required = true) @RequestParam String novelTitle,
            @Parameter(description = "Limit number of results", required = false) @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
            
        List<RecommendationDTO> recommendations = recommendationService.getSimilarNovels(novelTitle, limit);
        return ResponseEntity.ok(ApiResponse.success(recommendations,request.getRequest().getRequestURI()));
    }
    
    @GetMapping("/user")
    @Operation(summary = "Get user recommendations", description = "Returns recommendations based on user's reading history")
    public ResponseEntity<ApiResponse<List<RecommendationDTO>>> getUserRecommendations(
            @Parameter(description = "User ID", required = true) @RequestParam String userId,
            @Parameter(description = "Limit number of results", required = false) @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
            
        List<RecommendationDTO> recommendations = recommendationService.getUserRecommendations(userId, limit);
        return ResponseEntity.ok(ApiResponse.success(recommendations,request.getRequest().getRequestURI()));
    }

    @GetMapping("/hybrid")
    @Operation(summary = "Get hybrid recommendations", description = "Returns hybrid recommendations based on user's reading history")
    public ResponseEntity<ApiResponse<List<RecommendationDTO>>> getHybridRecommendations(
            @Parameter(description = "User ID", required = true) @RequestParam(name = "accountId", required = true) String userId,
            @Parameter(description = "Novel Title", required = true) @RequestParam(name = "novelTitle", required = true) String novelTitle,
            @Parameter(description = "Limit number of results", required = false) @RequestParam(name = "limit", defaultValue = "10") int limit,
            ServletWebRequest request) {

        List<RecommendationDTO> recommendations = recommendationService.getHybridRecommendations(userId, novelTitle,
                limit);
        return ResponseEntity.ok(ApiResponse.success(recommendations, request.getRequest().getRequestURI()));
    }

    @GetMapping("/newbie")
    @Operation(summary = "Get newbie recommendations", description = "Returns recommendations for new users")
    public ResponseEntity<ApiResponse<List<RecommendationDTO>>> getNewbieRecommendations(
            @Parameter(description = "Limit number of results", required = false) @RequestParam(defaultValue = "10") int limit,
            ServletWebRequest request) {
            
        List<RecommendationDTO> recommendations = novelService.getNewbieRecommendations(limit);
        return ResponseEntity.ok(ApiResponse.success(recommendations,request.getRequest().getRequestURI()));
    }
}