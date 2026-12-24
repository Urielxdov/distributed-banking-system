package com.banking.banking.customer.domain.exception;

import java.util.UUID;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(UUID id) {
        super("No existe un cliente con el id " + id);
    }
}
