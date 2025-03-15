package com.transaction.transaction_service.models.transaction;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


// This model represents a transaction in the system.

@Document(collection = "transactions")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Transaction {
    
    @Id
    private String id; // object id
    private String transactionId; // id from vnpay
    private String userId; // User who made the purchase
    private String productId; // Product id
    private int amount;
    private String status;
    private String paymentMethod; // vnpay or zalopay
    private LocalDateTime createAt; // Time of transaction occurred
    private LocalDateTime updateAt; // Time of transaction updated

    //    private String transactionType; // Type of transaction (purchase, refund) {enum}
    //    private String status; // state of transaction (pending, paid, failed)
    //    private String paymentStatus; // (processing, success, failed)
}
