package com.account.account_service.dtos.request;

import java.util.List;

import com.account.account_service.models.AccountEntity;
import com.account.account_service.models.dependence.BasicInfoEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountUpdateProfileReqDTO {
    @NotBlank(message = "Account ID is required")
    @Size(min = 10, max = 10, message = "Account ID must be 24 characters")
    @Schema(description = "Account ID", example = "ACC0000001", required = true)
    private String accountId;

    @NotBlank(message = "Username is required")
    @Size(min = 8, max = 20, message = "Username must be between 8 and 20 characters")
    @Schema(description = "Username", example = "admin", required = true)
    private String username;

    @Size(min = 8, max = 20, message = "Password must be between 8 and 20 characters")
    @NotBlank(message = "Password is required")
    @Schema(description = "Password", example = "admin", required = true)
    private String password;

    @Email
    @Schema(description = "Email", example = "abc@gmail.com", required = true)
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Alias is required")
    @Size(min = 4, max = 20, message = "Alias must be between 4 and 20 characters")
    @Schema(description = "Alias", example = "admin", required = true)
    private String alias;

    @Schema(description = "Role ID list", example = "[\"ROL0001\"]", required = true)
    @NotBlank(message = "Role ID list is required")
    private List<String> roleIdList;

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

    public AccountEntity toAccountEntity() {
        return AccountEntity.builder()
                .username(username)
                .password(password)
                .email(email)
                .alias(alias)
                .roleIdList(roleIdList)
                .basicInfo(new BasicInfoEntity(avatarPath, backgroundPath, phone, address, city, country, postalCode,
                        facebookLink, twitterLink, instagramLink, threadLink))
                .build();
    }
}
