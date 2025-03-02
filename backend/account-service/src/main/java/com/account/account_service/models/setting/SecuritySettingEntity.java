package com.account.account_service.models.setting;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecuritySettingEntity {
    private boolean twoFactorAuthentication;
    private boolean loginAlert;
    private boolean loginNotification;
}
