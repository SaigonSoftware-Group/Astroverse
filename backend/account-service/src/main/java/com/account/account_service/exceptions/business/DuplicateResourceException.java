package com.account.account_service.exceptions.business;

import com.account.account_service.exceptions.ApplicationException;

public class DuplicateResourceException extends ApplicationException {
    public DuplicateResourceException(Class<?> clazz, String field, Object value) {
        super(String.format("%s with %s: %s already exists", clazz.getSimpleName(), field, value), "DUPLICATE_RESOURCE");
    }
}
