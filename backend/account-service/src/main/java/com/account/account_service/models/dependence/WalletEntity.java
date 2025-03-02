package com.account.account_service.models.dependence;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WalletEntity {
    private Long meteorBalance; // tien de mua chuong truyen
    private Long moleculeBalance; // tien de rut ra
    private String walletId;
}
