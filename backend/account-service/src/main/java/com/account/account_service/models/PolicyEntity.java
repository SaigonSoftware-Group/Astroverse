package com.account.account_service.models;

import org.bson.types.ObjectId;

import lombok.Data;

@Data
public class PolicyEntity {
    private ObjectId id;
    private String name;
    private String description;
    private String created;
    private String updated;
    private String permission;
}
