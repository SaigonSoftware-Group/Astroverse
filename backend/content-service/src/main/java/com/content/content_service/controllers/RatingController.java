package com.content.content_service.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.ServletWebRequest;

import com.content.content_service.dtos.ChapterDTO.ChapterCreateDTO;
import com.content.content_service.dtos.ChapterDTO.ChapterResponseDTO;
import com.content.content_service.responses.ApiResponse;
import com.content.content_service.services.RatingService;
import com.content.content_service.dtos.RatingDTO.RatingCreateDTO;
import com.content.content_service.dtos.RatingDTO.RatingDeleteDTO;
import com.content.content_service.dtos.RatingDTO.RatingResponseDTO;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/rating")
@RequiredArgsConstructor
@Tag(name = "Rating", description = "Rating management endpoints")
public class RatingController {
    private final RatingService ratingService;

        
    @PostMapping
    public ResponseEntity<ApiResponse<RatingResponseDTO>> createRating(
            @Parameter(description = "Chapter details to create", required = true, schema = @Schema(implementation = ChapterCreateDTO.class))
            @Valid @RequestBody RatingCreateDTO ratingCreateDTO,
            ServletWebRequest request) {
        log.info("POST /api/v1/chapter {}", ratingCreateDTO);
        RatingResponseDTO createdRating = ratingService.rateNovel(ratingCreateDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(createdRating, request.getRequest().getRequestURI()));
    }
    @DeleteMapping
    public ResponseEntity<ApiResponse<String>> deleteRating(
            @Parameter(description = "Chapter details to create", required = true, schema = @Schema(implementation = ChapterCreateDTO.class))
            @Valid @RequestBody RatingDeleteDTO ratingDeleteDTO,
            ServletWebRequest request) {
        log.info("DELETE /api/v1/chapter {}", ratingDeleteDTO);
        ratingService.deleteRating(ratingDeleteDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created("Success", request.getRequest().getRequestURI()));
    }

}
