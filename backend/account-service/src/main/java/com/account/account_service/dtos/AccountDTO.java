package com.account.account_service.dtos;

import java.util.Date;

import org.bson.types.ObjectId;

import com.account.account_service.models.AccountEntity;

public record AccountDTO(
        String id,
        String username,
        String password,
        String alias,
        String email,
        Date created,
        Date updated,
        String roles) {

    public AccountDTO(AccountEntity accountEntity) {
        this(
                accountEntity.getId().toString(),
                accountEntity.getUsername(),
                accountEntity.getPassword(),
                accountEntity.getAlias(),
                accountEntity.getEmail(),
                accountEntity.getCreated(),
                accountEntity.getUpdated(),
                accountEntity.getRoles().toString());
    }

    public AccountEntity toAccountEntity() {
        return AccountEntity.builder()
                .id(new ObjectId())
                .username(username)
                .password(password)
                .alias(alias)
                .email(email)
                .build();
    }

}
