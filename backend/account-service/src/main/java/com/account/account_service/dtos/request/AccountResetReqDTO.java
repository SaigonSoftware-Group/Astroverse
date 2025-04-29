package com.account.account_service.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountResetReqDTO {
    private String accountId;
    private String newPassword;
    private String recoveryCode;
}
