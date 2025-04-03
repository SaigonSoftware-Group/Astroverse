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
public class NotificationSettingEntity {
    @Builder.Default
    private boolean receiveFollowingNotification = true; // default true, if false, user will not receive any notification when someone he follows
    @Builder.Default
    private boolean doNotReceiveAnyFollowingNotification = true;
    @Builder.Default
    private boolean allowCommentNotification = true; // default true, if false, user will not receive any notification when someone comments on his post or his comment
    @Builder.Default
    private boolean receiveFavListNotification = true; // default true, user will receive notification from his favorite list if have any updated
    @Builder.Default
    private boolean doNotReceiveAnyFavListNotification = false;
    @Builder.Default
    private boolean doNotReceiveAnyNotification = false; // default false, if true, user will not receive any notification

}
