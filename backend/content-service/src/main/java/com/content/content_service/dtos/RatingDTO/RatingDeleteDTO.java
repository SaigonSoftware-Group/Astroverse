package com.content.content_service.dtos.RatingDTO;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RatingDeleteDTO {
    @NotNull(message = "Novel ID is required")
    private String novelId;
    @NotNull(message = "Account ID is required")
    private String accountId;

}
