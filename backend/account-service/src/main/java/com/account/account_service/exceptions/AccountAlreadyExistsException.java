package com.account.account_service.exceptions;

import java.util.Arrays;

public class AccountAlreadyExistsException extends RuntimeException {
    private final String[] args;

    public AccountAlreadyExistsException(String... args) {
        this.args = args;
    }

    @Override
    public String toString() {
        return "AccountAlreadyExistsException " + Arrays.toString(args);
    }

}
