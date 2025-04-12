package com.transaction.transaction_service.enums;

public enum ProductType {
    CHAPTER("CHAPTER"),
    OTHER("OTHER");

    private String type;

    ProductType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
