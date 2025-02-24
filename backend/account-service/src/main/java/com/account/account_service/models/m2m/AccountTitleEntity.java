package com.account.account_service.models.m2m;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "account_title")
@CompoundIndex(name = "account_title_index", def = "{'accountId': 1, 'titleId': 1}", unique = true)
public class AccountTitleEntity {
    private String accountId;
    private String titleId;
    private String created;
}
