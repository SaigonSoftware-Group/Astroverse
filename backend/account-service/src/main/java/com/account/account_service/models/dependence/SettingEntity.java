package com.account.account_service.models.dependence;

import com.account.account_service.models.setting.GeneralSettingEntity;
import com.account.account_service.models.setting.NotificationSettingEntity;
import com.account.account_service.models.setting.PrivacySettingEntity;
import com.account.account_service.models.setting.SecuritySettingEntity;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Valid
public class SettingEntity {
    private GeneralSettingEntity generalSetting;
    private NotificationSettingEntity notificationSetting;
    private PrivacySettingEntity privacySetting;
    private SecuritySettingEntity securitySetting;

}
