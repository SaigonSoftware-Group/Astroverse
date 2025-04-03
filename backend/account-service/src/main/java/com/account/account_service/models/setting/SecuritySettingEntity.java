package com.account.account_service.models.setting;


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
public class SecuritySettingEntity {
    @Builder.Default
    private boolean twoFactorAuthentication = false;
    @Builder.Default
    private boolean loginAlert = true;
    @Builder.Default
    private boolean loginNotification = true;
}
