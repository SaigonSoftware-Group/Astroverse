package com.account.account_service.models.setting;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationSettingEntity {
    private boolean receiveFollowingNotification; // default true, if false, user will not receive any notification when someone he follows
    private boolean doNotReceiveAnyFollowingNotification;
    private boolean allowCommentNotification; // default true, if false, user will not receive any notification when someone comments on his post or his comment
    private boolean receiveFavListNotification; // default true, user will receive notification from his favorite list if have any updated
    private boolean doNotReceiveAnyFavListNotification;
    private boolean doNotReceiveAnyNotification; // default false, if true, user will not receive any notification

}
