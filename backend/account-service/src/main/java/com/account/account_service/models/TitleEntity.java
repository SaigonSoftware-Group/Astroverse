package com.account.account_service.models;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "title")
public class TitleEntity {
    private ObjectId id;
    private String name;
    private String description;
    private String created;
    private String updated;
}
