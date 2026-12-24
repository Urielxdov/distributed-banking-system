package com.banking.banking.customer.domain.exception;

public class InvalidPhoneException extends InvalidCustomerDataException {

    public InvalidPhoneException(String message) {
        super("phone", message);
    }
}
