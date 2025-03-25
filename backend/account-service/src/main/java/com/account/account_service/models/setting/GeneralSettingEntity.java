package com.account.account_service.models.setting;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@NotNull
public class GeneralSettingEntity {
    @Builder.Default
    private String font = "Arial";
    @Builder.Default
    private Integer fontSize = 16;
    @Builder.Default
    private String backgroundColor = "#FFFFFF";
    @Builder.Default
    private String language = "English";
    @Builder.Default
    private boolean darkMode = false;
}
