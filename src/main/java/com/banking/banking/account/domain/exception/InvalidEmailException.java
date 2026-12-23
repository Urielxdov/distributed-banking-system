package com.banking.banking.account.domain.exception;

public class InvalidEmailException extends InvalidCustomerDataException {

    public InvalidEmailException(String message) {
        super("email", message);
    }
}
