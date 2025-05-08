package com.account.account_service.exceptions.business;

import com.account.account_service.exceptions.ApplicationException;

public class ValidationException extends ApplicationException {
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR");
    }
}
