package com.account.account_service.exceptions.business;

import com.account.account_service.exceptions.ApplicationException;

public class ExpiredOTPException extends ApplicationException {
    public ExpiredOTPException() {
        super("OTP has expired", "EXPIRED_OTP");
    }
}
