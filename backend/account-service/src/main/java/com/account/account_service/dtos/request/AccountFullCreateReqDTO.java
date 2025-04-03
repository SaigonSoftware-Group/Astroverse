package com.account.account_service.dtos.request;

import java.util.Date;
import java.util.List;

import com.account.account_service.annotations.Password;
import com.account.account_service.enums.AccountLevel;
import com.account.account_service.enums.AccountStatus;
import com.account.account_service.enums.Gender;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountFullCreateReqDTO {

    // account info
    @NotBlank(message = "Username is required")
    @Size(min = 8, max = 20, message = "Username must be between 8 and 20 characters")
    private String username;
    @Email
    @NotBlank(message = "Email is required")
    private String email;
    @NotBlank(message = "Alias is required")
    @Size(min = 4, max = 20, message = "Alias must be between 4 and 20 characters")
    private String alias;
    private Date birthDate;
    @NotNull(message = "Role ID list is required")
    private List<String> roleIdList;

    private Gender gender;
    @Builder.Default
    private AccountStatus status = AccountStatus.ACTIVE;
    @Builder.Default
    private AccountLevel level = AccountLevel.VENUS;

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
    @Builder.Default
    private Long meteorBalance = 0L;
    @Builder.Default
    private Long moleculeBalance = 0L;

    // setting (update in the future)

}
