package com.mongodb.configserver.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "sequences")
@Data
@NoArgsConstructor
public class DatabaseSequence {
    @Id
    private String seqType;
    private long seq;
    
}