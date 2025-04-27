package com.transaction.transaction_service.dtos.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionRequestDTO {

    @Schema(description = "UserID", example = "duynguyen38")
    private String userId;

    private String accountWalletAddress;

    @Schema(description = "amount", example = "100000")
    @DecimalMin(value = "1000", message = "Amount must be greater than 10000")
    private int amount;

    @Schema(description = "description", example = "THANH TOAN DON HANG TEST")
    private String description;

    @Schema(description = "paymentMethod", example = "vnpay")
    private String paymentMethod;
}