package com.transaction.transaction_service.dtos.responses;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionResponseDTO {
    private String transactionId;
    private String userId;
    private String status;
}
