package com.account.account_service.models;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import com.account.account_service.enums.AccountLevel;
import com.account.account_service.enums.AccountStatus;
import com.account.account_service.models.dependence.BasicInfoEntity;
import com.account.account_service.models.dependence.SettingEntity;
import com.account.account_service.models.dependence.WalletEntity;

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
    private ObjectId id;
    
    private BasicInfoEntity basicInfo;

    private SettingEntity setting;

    private WalletEntity wallet; 

    private String email;
    private String username;
    private String password;
    private String alias;
    private String mfaDevice;
    private String refreshToken;
    
    private Date created;
    private Date updated;
    private Date birthDate;
    private Date lastLogin;

    private Long exp; // experience point

    private AccountStatus status;
    private AccountLevel level; 

    private List<ObjectId> favList; // favorite novel list
    private List<ObjectId> historyList; // history reading list, should be ordered by lastDate
    private List<ObjectId> publishedList; // published novel list
    private List<ObjectId> draftList; // draft list, should be ordered by lastDate
    private List<ObjectId> artifactList; // artifact list optional
    private List<ObjectId> transactionList; // transaction list
    private List<ObjectId> reportList; // report list
    private List<ObjectId> voucherList; // voucher list
    private List<ObjectId> followerList; // follower list
    private List<ObjectId> followingList; // following list
    private List<ObjectId> postedList; // posted novel list optional
    private List<ObjectId> commentList; // comment list
    private List<ObjectId> likeList; // like list
    private List<ObjectId> savedPostList; // saved post list optional
    private List<ObjectId> sharedPostList; // shared post list optional

    private List<String> oldRefreshTokenList; 
    private List<String> oldAccessTokenList;
    private List<String> oldPasswordList;
}
