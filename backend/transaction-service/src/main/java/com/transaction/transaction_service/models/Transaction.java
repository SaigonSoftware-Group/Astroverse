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
    private String id; // Transaction Id
    private String userId; // User who made the purchaes
    private String itemType; // "chapter" or "premium"
    private String itemId; // ID of the purchased item (chapter123, sub_monthly)
    private double price; //
    private String paymentMethod; // Zalo_pay
    private String status; // PENDING; SUCCESS; FAILED
    private LocalDateTime timestamp; // Time of transaction occurred
}
