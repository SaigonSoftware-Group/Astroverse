package com.account.account_service.models.setting;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GeneralSettingEntity {
    private String font;
    private String fontSize;
    private String backgroundColor;
    private String language;
    private boolean darkMode;
}
