package com.account.account_service.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "verificationToken")
public class VerificationTokenEntity {
    @Id
    private String verificationToken;
    private String accountId;
    private String password;
    private long expiredAt;
}
