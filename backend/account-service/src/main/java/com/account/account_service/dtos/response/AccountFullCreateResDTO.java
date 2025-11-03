package com.account.account_service.dtos.response;

import java.util.Date;
import java.util.List;

import com.account.account_service.enums.AccountLevel;
import com.account.account_service.enums.AccountStatus;
import com.account.account_service.enums.Gender;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountFullCreateResDTO {
    private String accountId;
    // account info
    private String username;
    private String email;
    private String alias;
    private Date birthDate;
    private List<String> roleIdList;

    private Date created;
    private Date updated;
    private Date lastLogin;

    private Long exp;
    private AccountStatus status;
    private AccountLevel level;
    private Boolean isPremium;
    private List<String> oldPasswordList;
    private List<String> boughtList;

    private Gender gender;

    // basic info
    private String avatarPath;
    private String backgroundPath;
    private String phone;
    private String address;
    private String city;
    private String country;
    private String postalCode;
    private String facebookLink;
    private String twitterLink;
    private String instagramLink;
    private String threadLink;

    // wallet
    private Boolean pinCodeEnable;
    private String walletAddress;
    private Long balance;

    // setting (update in the future)

}
