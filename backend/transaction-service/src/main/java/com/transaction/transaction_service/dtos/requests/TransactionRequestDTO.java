package com.transaction.transaction_service.dtos.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionRequestDTO {

    @Schema(description = "UserID", example = "duynguyen38")
    private String userId;

    @Schema(description = "amount", example = "100000")
    private int amount;

    @Schema(description = "description", example = "THANH TOAN DON HANG TEST")
    private String description;

    @Schema(description = "paymentMethod", example = "vnpay")
    private String paymentMethod;
}