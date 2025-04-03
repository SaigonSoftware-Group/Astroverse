package com.account.account_service.services;

import org.springframework.stereotype.Service;

import com.account.account_service.dtos.request.AccountCreateReqDTO;
import com.account.account_service.dtos.request.AccountLoginReqDTO;
import com.account.account_service.dtos.request.AccountLogoutReqDTO;
import com.account.account_service.dtos.request.AccountResetReqDTO;
import com.account.account_service.dtos.request.RefreshATReqDTO;
import com.account.account_service.dtos.response.AccountCreateResDTO;

@Service
public interface AuthService {
    AccountCreateResDTO save(AccountCreateReqDTO accountDTO);

    boolean verifyAccount(String token);

    boolean resetPassword(String token, AccountResetReqDTO reqDTO);

    boolean sendResetPasswordEmail(String accountId, String email);

    <T> T login(AccountLoginReqDTO accountDTO, Class<T> responseType);

    <T> T loginOAuth(String authorizationCode, Class<T> responseType);

    <T> T refreshAccessToken(RefreshATReqDTO reqDTO, Class<T> responseType);

    boolean logout(AccountLogoutReqDTO reqDTO);

    boolean logoutAll(String accountId);
}
