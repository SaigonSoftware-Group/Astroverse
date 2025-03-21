package com.account.account_service.dtos.request;

import java.util.List;

import com.account.account_service.annotations.Password;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.utils.HashUtil;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountCreateReqDTO {
    @NotBlank(message = "Username is required")
    @Size(min = 8, max = 20, message = "Username must be between 8 and 20 characters")
    @Schema(description = "Username", example = "USERDEMO1", required = true)
    private String username;

    @Password(message = "Password must contain at least 8 characters, 1 uppercase letter, 1 lowercase letter, 1 number and 1 special character")
    @Schema(description = "Password", example = "Vietlink@2024", required = true)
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
    @NotEmpty(message = "Role ID list is required")
    private List<String> roleIdList;

    public AccountEntity toAccountEntity() {
        return AccountEntity.builder()
                .username(username)
                .password(HashUtil.hashPassword(password))
                .email(email)
                .alias(alias)
                .roleIdList(roleIdList)
                .build();
    }
}
