package com.account.account_service.dtos.request;

import java.util.Date;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.account.account_service.annotations.Password;
import com.account.account_service.enums.AccountLevel;
import com.account.account_service.enums.AccountStatus;
import com.account.account_service.enums.Gender;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class AccountFullUpdateReqDTO {
    @NotBlank(message = "AccountId is required")
    @Size(min = 10, max = 10, message = "AccountId must be 10 characters")
    private String accountId;

    // account info
    @NotBlank(message = "Username is required")
    @Size(min = 8, max = 20, message = "Username must be between 8 and 20 characters")
    private String username;
    // @Password(message = "Password must contain at least 8 characters, 1 uppercase
    // letter, 1 lowercase letter, 1 number and 1 special character")
    // @NotBlank(message = "Password is required")
    private String password;
    @Email
    @NotBlank(message = "Email is required")
    private String email;
    // @NotBlank(message = "Alias is required")
    @Size(min = 4, max = 20, message = "Alias must be between 4 and 20 characters")
    private String alias;
    private Date birthDate;
    // @NotNull(message = "Role ID list is required")
    private List<String> roleIdList;

    private Gender gender;
    @Builder.Default
    private AccountStatus status = AccountStatus.ACTIVE;
    @Builder.Default
    private AccountLevel level = AccountLevel.VENUS;
    // basic info

    private Boolean isPremium;

    // image url
    private String uploadAvatarPath;
    private String uploadBackgroundPath;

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
    private Long balance;

    // setting (update in the future)

}
