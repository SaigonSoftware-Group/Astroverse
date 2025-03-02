package com.account.account_service.exceptions;

public class DuplicateException extends RuntimeException {
    public DuplicateException(String keyword) {
        super(String.format("'%s' already exists", keyword));
    }
}