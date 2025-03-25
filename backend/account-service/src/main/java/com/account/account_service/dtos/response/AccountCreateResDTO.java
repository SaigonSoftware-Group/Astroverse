package com.account.account_service.dtos.response;

import java.util.Date;

import com.account.account_service.models.AccountEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountCreateResDTO {
    private String accountId;
    private String username;
    private String email;
    private String alias;
    private Date created;
    private Date updated;

    public AccountCreateResDTO(AccountEntity accountEntity) {
        this.accountId = accountEntity.getAccountId();
        this.username = accountEntity.getUsername();
        this.email = accountEntity.getEmail();
        this.alias = accountEntity.getAlias();
        this.created = accountEntity.getCreated();
        this.updated = accountEntity.getUpdated();
    }
}
