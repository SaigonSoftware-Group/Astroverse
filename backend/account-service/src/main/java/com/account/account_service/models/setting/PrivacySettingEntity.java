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
public class PrivacySettingEntity {
    @Builder.Default
    private boolean showEmail = true;
    @Builder.Default
    private boolean showPhone = true;
    @Builder.Default
    private boolean allowUtilizingPersonalData = true;
    @Builder.Default
    private boolean allowReceiveMessageFromStranger = true;
    @Builder.Default
    private boolean allowSystemRecommendation = true;
}
