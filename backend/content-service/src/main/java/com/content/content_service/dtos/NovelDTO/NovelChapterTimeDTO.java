package com.content.content_service.dtos.NovelDTO; // Or a suitable sub-package like dtos.request

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NovelChapterTimeDTO {

    @NotBlank(message = "novelId cannot be blank")
    private String novelId;
    private String chapterId;
    private Long time; // Use Long for epoch milliseconds
}