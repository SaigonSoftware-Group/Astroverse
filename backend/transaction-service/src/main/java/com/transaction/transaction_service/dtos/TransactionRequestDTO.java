package com.transaction.transaction_service.dtos;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionRequestDTO {
    private String userId;
    private String novelId;
    private String chapterId;
    private double price;
    private String paymentMethod;
}