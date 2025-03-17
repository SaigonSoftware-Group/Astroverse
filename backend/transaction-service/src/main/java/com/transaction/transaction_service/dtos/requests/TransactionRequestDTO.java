package com.transaction.transaction_service.dtos.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionRequestDTO {

    @Schema(description = "UserID", example = "duynguyen38")
    private String userId;

    @Schema(description = "transactionId", example = "TRANS00001")
    private String transactionId;

    @Schema(description = "productId", example = "CHAP001")
    private String productId;

    @Schema(description = "amount", example = "100000")
    private int amount;

    @Schema(description = "description", example = "THANH TOAN DON HANG TEST")
    private String description;

    @Schema(description = "paymentMethod", example = "vnpay")
    private String paymentMethod;
}