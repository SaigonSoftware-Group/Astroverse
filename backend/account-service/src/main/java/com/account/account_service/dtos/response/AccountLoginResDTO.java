package com.account.account_service.dtos.response;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountLoginResDTO {

    // Account information
    private String accountId;

    // Authentication tokens
    private String accessToken;
    private String refreshToken;
    
    // Token metadata
    private Date accessTokenExpiry;
    private Date refreshTokenExpiry;
    
    // Authorization information
    private List<String> roles;
    
}