package com.banking.banking.customer.domain.exception;

public class InvalidSearchException extends InvalidCustomerDataException {

    public InvalidSearchException(String message) {
        super("search", message);
    }
}
