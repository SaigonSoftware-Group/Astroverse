package com.transaction.transaction_service.dtos.requests;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransferRequestDTO {
    private String fromAccountId;
    private String toAccountId;
    private Long amount;
}
