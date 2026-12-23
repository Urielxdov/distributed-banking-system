package com.banking.banking.account.domain.exception;

public class InvalidCurpException extends InvalidCustomerDataException {

    public InvalidCurpException(String message) {
        super("curp", message);
    }
}
