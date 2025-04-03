package com.account.account_service.exceptions.technical;

import com.account.account_service.exceptions.ApplicationException;

public class ExternalServiceException extends ApplicationException {
    public ExternalServiceException(String message) {
        super(message, "EXTERNAL_SERVICE_ERROR");
    }

}
