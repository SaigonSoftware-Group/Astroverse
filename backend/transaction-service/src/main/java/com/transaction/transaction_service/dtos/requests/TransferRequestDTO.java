package com.transaction.transaction_service.dtos.requests;

import com.transaction.transaction_service.enums.ProductType;

import com.transaction.transaction_service.enums.VerifyType;
import jakarta.validation.constraints.DecimalMin;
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
    private String fromAccountWalletAddress;
    private String toAccountId;
    private String toAccountWalletAddress;
    private VerifyType verifyType;
    private String verifyString;
    @DecimalMin(value = "1", message = "Amount must be greater than 1")
    private Long amount;
    private String productId;
    @Builder.Default
    private ProductType productType = ProductType.OTHER;
    private String description;
}
