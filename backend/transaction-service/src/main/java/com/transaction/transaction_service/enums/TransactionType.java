package com.transaction.transaction_service.enums;

public enum TransactionType {
    TRANSFER("transfer"),
    // REFUND("refund"),
    DEPOSIT("deposit"),
    WITHDRAW("withdraw");

    private final String value;

    TransactionType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
