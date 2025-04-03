package com.account.account_service.models.dependence;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasicInfoEntity {

    @Builder.Default
    private String avatarPath = "default_avatar.png";

    @Builder.Default
    private String backgroundPath = "default_background.png";

    // private String title; // title of account


    private String phone;
    private String address;
    private String city;
    private String country;
    private String postalCode;

    private String facebookLink;
    private String twitterLink;
    private String instagramLink;
    private String threadLink;

}
