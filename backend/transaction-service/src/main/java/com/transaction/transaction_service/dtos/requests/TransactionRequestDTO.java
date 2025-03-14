package com.transaction.transaction_service.dtos.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionRequestDTO {

    @Schema(description = "User ID", example = "duynguyen38")
    private String userId;
    private String totalAmount;
    private String transactionType;
    private String status;
    private String paymentStatus;
    private String paymentMethod;
}