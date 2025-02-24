package com.account.account_service.models.m2m;

import java.util.Date;

import org.bson.types.ObjectId;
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
@Document(collection = "account_role")
@CompoundIndex(name = "account_role_index", def = "{'accountId': 1, 'roleId': 1}", unique = true)
public class AccountRoleEntity {
    private ObjectId accountId;
    private ObjectId roleId;
    private Date created;
}
