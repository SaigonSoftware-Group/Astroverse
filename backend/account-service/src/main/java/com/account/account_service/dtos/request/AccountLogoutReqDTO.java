package com.account.account_service.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountLogoutReqDTO {
    private String accountId;
    // private String accessToken; // this can be used to improve in the future
    private String refreshToken;
}
