package com.account.account_service.exceptions.business;

import com.account.account_service.exceptions.ApplicationException;

public class AuthenticationException extends ApplicationException {
    public AuthenticationException(String message) {
        super(message, "AUTHENTICATION_FAILED");
    }
}
