package com.account.account_service.models;

import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountEntity {
    private ObjectId id;
    private String username;
    private String password;
    private String alias;
    private String email;
    private Date created;
    private Date updated;
    private List<String> roles;
}
