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
    private String avatarPath = "https://i.pinimg.com/736x/64/86/4a/64864aa02c87b309d484171413a5b3bd.jpg";
    private String backgroundPath;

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
