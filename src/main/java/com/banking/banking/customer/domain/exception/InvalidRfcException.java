package com.banking.banking.customer.domain.exception;

public class InvalidRfcException extends InvalidCustomerDataException {

    public InvalidRfcException(String message) {
        super("rfc", message);
    }
}
