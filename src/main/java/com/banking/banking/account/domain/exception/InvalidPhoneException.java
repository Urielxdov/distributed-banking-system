package com.banking.banking.account.domain.exception;

public class InvalidPhoneException extends InvalidCustomerDataException {

    public InvalidPhoneException(String message) {
        super("phone", message);
    }
}
