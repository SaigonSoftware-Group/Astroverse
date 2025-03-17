package com.transaction.transaction_service.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ZaloPayResponseDTO {
    private String transactionId;
    private String status;
    private String url;
}
