package com.transaction.transaction_service.events;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class TransactionStatusEvent extends ApplicationEvent {

    private final String transactionId;
    private final String status;

    public TransactionStatusEvent(Object source, String transactionId, String status) {
        super(source);
        this.transactionId = transactionId;
        this.status = status;
    }

}
