package com.transaction.transaction_service.enums;

public enum WithdrawStatus {
    PENDING("PENDING"),
    ACCEPTED("ACCEPTED"),
    CANCEL("CANCEL"),
    REJECTED("REJECTED");

    private String status;

    WithdrawStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
