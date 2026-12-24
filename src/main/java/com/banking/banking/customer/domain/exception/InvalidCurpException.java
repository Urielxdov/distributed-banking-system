package com.banking.banking.customer.domain.exception;

public class InvalidCurpException extends InvalidCustomerDataException {

    public InvalidCurpException(String message) {
        super("curp", message);
    }
}
