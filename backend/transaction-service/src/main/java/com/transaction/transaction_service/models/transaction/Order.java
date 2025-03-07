package com.transaction.transaction_service.models.transaction;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;



// This model represents an order in the transaction
// including the products (manga or chapters or premium) that the user has selected to purchase
// Each order will contain details like price, quantity,...

@Document(collection = "orders")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Order {
    
    @Id
    private String id;
    private String transactionId; // Link the order to a transaction
    private String productId; // Product Id
    private Integer quantity; // Quantity of product
    private Double price;
    private String status; // Order status (pending, success, failed)
    private LocalDateTime createAt; // Time of transaction occurred
    private LocalDateTime updateAt; // Time of transaction updated

}
