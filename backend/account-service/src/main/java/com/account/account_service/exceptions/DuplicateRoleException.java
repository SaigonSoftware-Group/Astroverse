package com.account.account_service.exceptions;

public class DuplicateRoleException extends RuntimeException {
    public DuplicateRoleException(String roleName) {
        super(String.format("Role with name '%s' already exists", roleName));
    }
}