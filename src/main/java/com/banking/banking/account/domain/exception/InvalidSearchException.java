package com.banking.banking.account.domain.exception;

public class InvalidSearchException extends InvalidCustomerDataException {

    public InvalidSearchException(String message) {
        super("search", message);
    }
}
