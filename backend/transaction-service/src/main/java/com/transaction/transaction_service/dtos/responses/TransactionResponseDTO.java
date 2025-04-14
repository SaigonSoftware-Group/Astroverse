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

    public TransactionResponseDTO(String userId, String status, String transId) {
        this.userId = userId;
        this.status = status;
        this.transactionId = transId;
    }
}
