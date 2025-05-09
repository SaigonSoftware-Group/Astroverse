package com.account.account_service.models;


import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.account.account_service.enums.PaymentStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.util.Pair;

import com.account.account_service.enums.AccountLevel;
import com.account.account_service.enums.AccountStatus;
import com.account.account_service.enums.Gender;
import com.account.account_service.models.dependence.BasicInfoEntity;
import com.account.account_service.utils.DateUtil;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
    private String _id;

    @Indexed(unique = true)
    @Size(min = 10, max = 10)
    private String accountId;

    @Valid
    @Builder.Default
    private BasicInfoEntity basicInfo = BasicInfoEntity.builder().build();

    // @Valid
    // private SettingEntity setting;

    @Builder.Default
    private Long balance = 0L;

    @Indexed(unique = true)
    @Email
    @NotNull
    @NotEmpty
    private String email;

    @Builder.Default
    private Gender gender = Gender.UNIDENTIFIED;

    @NotNull
    @NotEmpty
    @Size(min = 8, max = 20)
    @Indexed(unique = true)
    private String username;

    @Size(min = 8, max = 20)
    @NotNull
    @NotEmpty
    private String password;

    @NotEmpty
    @NotNull
    @Size(min = 2, max = 20)
    private String alias;

    private String walletAddress;

    private String encryptedRecoveryCode;

    @Builder.Default
    private Boolean pinCodeEnable = false;

    private String encryptedPinCode;
    private String shareEncryptedByPassword;

    @Builder.Default
    private Date created = DateUtil.getCurrentByTimeZone(ZoneId.of("UTC"));

    @Builder.Default
    private Date updated = DateUtil.getCurrentByTimeZone(ZoneId.of("UTC"));
    private Date birthDate;
    private Date lastLogin;

    @Builder.Default
    private Long exp = 0L;

    @Builder.Default
    private AccountStatus status = AccountStatus.INACTIVE;

    @Builder.Default
    private AccountLevel level = AccountLevel.VENUS;

    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.DEACTIVATED;

    @Builder.Default
    private Boolean isPremium = false;

    @Builder.Default
    private List<String> roleIdList = new ArrayList<>();

    @Builder.Default
    private List<String> favList = new ArrayList<>();

    @Builder.Default
    private List<String> rateList = new ArrayList<>();

    // key: novelId_chapterId
    @Builder.Default
    private List<Map<String, Pair<String,Long>>> historyList = new ArrayList<>();

    @Builder.Default
    private List<String> publishedList = new ArrayList<>();

    @Builder.Default
    private List<String> draftList = new ArrayList<>();

    @Builder.Default
    private List<String> boughtList = new ArrayList<>();

    @Builder.Default
    private List<String> refreshTokenList = new ArrayList<>();

    @Builder.Default
    private List<String> oldRefreshTokenList = new ArrayList<>();

    @Builder.Default
    private List<String> oldPasswordList = new ArrayList<>();
}
