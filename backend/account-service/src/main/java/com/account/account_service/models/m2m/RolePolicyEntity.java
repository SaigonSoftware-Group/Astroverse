package com.account.account_service.models.m2m;

import java.util.Date;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "role_policy")
@CompoundIndex(name = "role_policy_index", def = "{'roleId': 1, 'policyId': 1}", unique = true)
public class RolePolicyEntity {
    private String roleId;
    private String policyId;
    private Date created;
}
