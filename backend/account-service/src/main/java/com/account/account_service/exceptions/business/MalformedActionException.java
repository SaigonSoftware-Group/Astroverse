package com.account.account_service.exceptions.business;

import com.account.account_service.exceptions.ApplicationException;

public class MalformedActionException extends ApplicationException {
    public MalformedActionException() {
        super("Malformed action", "MALFORMED_ACTION");
    }
}
