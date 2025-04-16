package com.account.account_service.models.dependence;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@NotNull
public class WalletEntity {
    @Builder.Default
    private Long balance = 0L;
    
    @NotEmpty
    private String walletId;
}
