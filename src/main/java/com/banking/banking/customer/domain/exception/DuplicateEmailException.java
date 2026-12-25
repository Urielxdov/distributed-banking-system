package com.banking.banking.customer.domain.exception;

public class DuplicateEmailException extends DuplicateCustomerException {

    public DuplicateEmailException() {
        super("email", "Ya existe un cliente con ese correo");
    }
}
