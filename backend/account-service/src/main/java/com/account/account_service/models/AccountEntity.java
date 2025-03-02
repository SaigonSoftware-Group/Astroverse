package com.account.account_service.models;

import java.util.ArrayList;
import java.util.Date;
// import java.util.List;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import com.account.account_service.enums.AccountLevel;
import com.account.account_service.enums.AccountStatus;
// import com.account.account_service.models.dependence.BasicInfoEntity;
// import com.account.account_service.models.dependence.SettingEntity;
// import com.account.account_service.models.dependence.WalletEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "account")
@CompoundIndex(name = "account_index", def = "{'email': 1, 'username': 1}", unique = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountEntity {
    @Id
    private ObjectId id;

    // private BasicInfoEntity basicInfo;

    // private SettingEntity setting;

    // private WalletEntity wallet;

    private String email;

    private String username;

    private String password;

    private String alias;

    private Date created;
    private Date updated;
    private Date birthDate;
    private Date lastLogin;

    @Builder.Default
    private Long exp = 0L;

    @Builder.Default
    private AccountStatus status = AccountStatus.INACTIVE;

    @Builder.Default
    private AccountLevel level = AccountLevel.VENUS;

    @Builder.Default
    private List<ObjectId> roleIdList = new ArrayList<>();

    // @Builder.Default
    // private List<ObjectId> favList = new ArrayList<>();

    // @Builder.Default
    // private List<ObjectId> historyList = new ArrayList<>();

    // @Builder.Default
    // private List<ObjectId> publishedList = new ArrayList<>();

    @Builder.Default
    private List<String> oldRefreshTokenList = new ArrayList<>();
    
    @Builder.Default
    private List<String> oldPasswordList = new ArrayList<>();
}
