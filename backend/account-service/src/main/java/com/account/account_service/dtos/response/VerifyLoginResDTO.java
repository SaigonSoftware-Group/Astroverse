package com.account.account_service.dtos.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerifyLoginResDTO {
    private String accountId;
    private String username;
    private String password;
    private List<String> roleNameList;
    private List<String> oldRefreshTokenList;
}
