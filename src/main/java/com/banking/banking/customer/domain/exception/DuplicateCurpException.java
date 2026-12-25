package com.banking.banking.customer.domain.exception;

public class DuplicateCurpException extends DuplicateCustomerException {

    public DuplicateCurpException() {
        super("curp", "Ya existe un cliente con esa CURP");
    }
}
