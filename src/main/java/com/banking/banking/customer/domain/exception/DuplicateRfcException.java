package com.banking.banking.customer.domain.exception;

public class DuplicateRfcException extends DuplicateCustomerException {

    public DuplicateRfcException() {
        super("rfc", "Ya existe un cliente con ese RFC");
    }
}
