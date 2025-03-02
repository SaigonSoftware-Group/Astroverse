package com.account.account_service.models;

import org.bson.types.ObjectId;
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
@Document(collection = "policy")
public class PolicyEntity {
    @Id
    private ObjectId id;

    private String name;
    private String description;
    private String created;
    private String updated;
    private String permission;
}
