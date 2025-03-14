package com.transaction.transaction_service.dtos.requests;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentRequestDTO {
    private String status;
    private String message;
    private String URL;
}
