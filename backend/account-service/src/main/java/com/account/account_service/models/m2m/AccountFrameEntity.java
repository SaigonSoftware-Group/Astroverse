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
@Document(collection = "account_frame")
@CompoundIndex(name = "account_frame_index", def = "{'accountId': 1, 'frameId': 1}", unique = true)
public class AccountFrameEntity {
    private String accountId;
    private String frameId;
    private String created;
}
