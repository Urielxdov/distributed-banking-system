package com.banking.banking.customer.domain.exception;

public class InvalidEmailException extends InvalidCustomerDataException {

    public InvalidEmailException(String message) {
        super("email", message);
    }
}
