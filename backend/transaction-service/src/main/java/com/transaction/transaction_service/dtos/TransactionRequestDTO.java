package com.transaction.transaction_service.dtos;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionRequestDTO {
    private String userId;
    private String itemType;
    private String itemId;
    private double price;
    private String paymentMethod;
}