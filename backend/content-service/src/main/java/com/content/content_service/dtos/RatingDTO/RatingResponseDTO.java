package com.content.content_service.dtos.RatingDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RatingResponseDTO {
    @NotNull(message = "Novel ID is required")
    private String novelId;
    @NotNull(message = "Account ID is required")
    private String accountId;
    @NotNull(message = "Rating is required")
    private Integer rating;

}
