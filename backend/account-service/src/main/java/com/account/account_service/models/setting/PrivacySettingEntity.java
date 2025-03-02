package com.account.account_service.models.setting;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrivacySettingEntity {
    private boolean showEmail;
    private boolean showPhone;
    private boolean allowUtilizingPersonalData;
    private boolean allowReceiveMessageFromStranger;
    private boolean allowSystemRecommendation;
}
