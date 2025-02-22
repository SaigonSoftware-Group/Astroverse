package com.account.account_service.models;

import java.util.List;

import org.bson.types.ObjectId;

import lombok.Data;

@Data
public class RoleEntity {
    private ObjectId id;
    private String name;
    private String description;
    private String created;
    private String updated;
    private List<String> Policies;
}
