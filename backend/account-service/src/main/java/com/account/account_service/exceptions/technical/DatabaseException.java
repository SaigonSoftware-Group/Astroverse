package com.account.account_service.exceptions.technical;

import com.account.account_service.exceptions.ApplicationException;

public class DatabaseException extends ApplicationException {
    public DatabaseException(String message) {
        super(message, "DATABASE_ERROR");
    }
    
}
