package com.account.account_service.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "sequences")
@Data
@NoArgsConstructor
public class DatabaseSequence {
    @Id
    private String seqType; // account, role, transaction,...
    private long seq;
    
}