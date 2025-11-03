package com.account.account_service.dtos.request;

import com.account.account_service.annotations.Password;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class AccountLoginReqDTO {
    @NotBlank
    @NotEmpty
    @Size(min = 8, max = 24)
    @Schema(description = "Username of the account", example = "USERDEMO1")
    private String username;
    @Password
    @Schema(description = "Password of the account", example = "Vietlink@2024")
    private String password;
}
