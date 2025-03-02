package com.account.account_service.dtos;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;

import com.account.account_service.enums.AccountLevel;
import com.account.account_service.enums.AccountStatus;
import com.account.account_service.models.AccountEntity;

public record AccountDTO(
                String id,

                // BasicInfoDTO basicInfo,

                // SettingDTO setting,

                // WalletDTO wallet,

                String email,
                String username,
                String password,
                String alias,
                // String mfaDevice,

                String refreshToken,
                String accessToken,

                Date created,
                Date updated,
                Date birthDate,
                Date lastLogin,

                Long exp,

                AccountStatus status,
                AccountLevel level,

                List<String> roleIdList,
                // List<String> favList,
                // List<String> historyList,
                // List<String> publishedList,
                // List<String> draftList,
                // List<String> transactionList,

                List<String> oldRefreshTokenList,
                List<String> oldPasswordList) {
        public AccountDTO(AccountEntity accountEntity) {
                this(
                                accountEntity.getId() == null ? null : accountEntity.getId().toString(),
                                accountEntity.getEmail(),
                                accountEntity.getUsername(),
                                accountEntity.getPassword(),
                                accountEntity.getAlias(),
                                new String(),
                                new String(),
                                accountEntity.getCreated(),
                                accountEntity.getUpdated(),
                                accountEntity.getBirthDate(),
                                accountEntity.getLastLogin(),
                                accountEntity.getExp(),
                                accountEntity.getStatus(),
                                accountEntity.getLevel(),
                                accountEntity.getRoleIdList().stream().map(ObjectId::toString).toList(),
                                accountEntity.getOldRefreshTokenList(),
                                accountEntity.getOldPasswordList());
        }

        public AccountEntity toAccountEntity() {
                return AccountEntity.builder()
                                .id(this.id == null ? null : new ObjectId(id))
                                .email(this.email)
                                .username(this.username)
                                .password(this.password)
                                .alias(this.alias)
                                .created(this.created)
                                .updated(this.updated)
                                .birthDate(this.birthDate)
                                .lastLogin(this.lastLogin)
                                .exp(this.exp)
                                .status(this.status)
                                .level(this.level)
                                .roleIdList(this.roleIdList.stream().map(ObjectId::new).toList())
                                .oldRefreshTokenList(this.oldRefreshTokenList)
                                .oldPasswordList(this.oldPasswordList)
                                .build();
        }

        public boolean isValid() {
                return this.username != null && this.username.isEmpty() &&
                                this.email != null && this.email.isEmpty() &&
                                this.password != null && this.password.isEmpty() &&
                                this.alias != null && this.alias.isEmpty();
        }
}
