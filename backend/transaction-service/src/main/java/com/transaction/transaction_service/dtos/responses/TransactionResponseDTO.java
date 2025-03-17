package com.transaction.transaction_service.dtos.responses;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionResponseDTO {
    private String userId;
    private String transactionId;
    private String status;
    private String url;

    public TransactionResponseDTO(VnPayResponseDTO vnPayResponse) {
        this.status = vnPayResponse.getStatus();
        this.url = vnPayResponse.getUrl();
    }

    public TransactionResponseDTO(String transactionId, String userId, String status) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.status = status;
    }
}
