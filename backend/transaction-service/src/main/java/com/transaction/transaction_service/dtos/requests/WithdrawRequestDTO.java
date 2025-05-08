package com.transaction.transaction_service.dtos.requests;

import java.util.Date;

import com.transaction.transaction_service.enums.VerifyType;
import com.transaction.transaction_service.enums.WithdrawStatus;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class WithdrawRequestDTO {
    private String accountId;
    private String accountWalletAddress;
    private VerifyType verifyType;
    private String verifyString;
    @DecimalMin(value = "10", message = "Amount must be greater than 10000")
    private Long amount;
}
