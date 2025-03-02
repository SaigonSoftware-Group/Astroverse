package com.account.account_service.models.dependence;

import com.account.account_service.dtos.BasicInfoDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BasicInfoEntity {
    private String avatarPath;
    private String backgroundPath;

    private String title; // title of account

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
