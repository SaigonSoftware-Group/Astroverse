package com.transaction.transaction_service.models;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "transactions")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Transaction {
    
    @Id
    private String id;
    private String userId;
    private String novelId;
    private String chapterId;
    private double price;
    private String paymentMethod;
    private String status;
    private LocalDateTime timestamp;  
}
