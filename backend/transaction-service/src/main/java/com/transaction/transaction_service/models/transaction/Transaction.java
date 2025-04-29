package com.transaction.transaction_service.models.transaction;

import java.time.LocalDateTime;

import com.transaction.transaction_service.enums.Legitimate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.transaction.transaction_service.enums.TransactionType;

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
    private String accountWalletAddress;
    private String toAccountId; // Account id of the user receiving the money
    private String toAccountWalletAddress;
    private String productId; // Product id
    private int amount;
    private String status;
    private String paymentMethod; // vnpay or zalopay
    @Builder.Default
    private LocalDateTime createAt = LocalDateTime.now(); // Time of transaction creation
    private LocalDateTime updateAt; // Time of transaction updated
    private String description; // Description of the transaction
    @Builder.Default
    private Legitimate legitimate = Legitimate.OFFCHAIN;

    @Builder.Default
    private TransactionType transactionType = TransactionType.DEPOSIT; // Type of transaction (transfer, purchase, etc.)
    // private String status; // state of transaction (pending, paid, failed)
    // private String paymentStatus; // (processing, success, failed)
}
