package com.account.account_service.enums;

public enum AccountStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED,
    DELETED;

    public boolean isActive() {
        return this == ACTIVE;
    }

    public boolean canActivate() {
        return this == INACTIVE || this == SUSPENDED;
    }
}