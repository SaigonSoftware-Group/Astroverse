package com.account.account_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuthUserInfo {
    private String id;
    private String email;
    private String name;
    private String pictureUrl;
    private String locale;
    private String provider; // "google", "facebook", etc.
}