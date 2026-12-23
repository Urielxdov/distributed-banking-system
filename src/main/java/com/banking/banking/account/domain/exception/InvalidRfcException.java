package com.banking.banking.account.domain.exception;

public class InvalidRfcException extends InvalidCustomerDataException {

    public InvalidRfcException(String message) {
        super("rfc", message);
    }
}
