package com.transaction.transaction_service.dtos.requests;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionRequestDTO {
    private String userId;
    private String totalAmount;
    private String status;
    private String paymentStatus;
    private String paymentMethod;
}