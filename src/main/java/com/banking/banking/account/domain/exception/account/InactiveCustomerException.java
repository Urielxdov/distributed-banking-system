package com.banking.banking.account.domain.exception.account;

import java.util.UUID;

public class InactiveCustomerException extends RuntimeException {

    public InactiveCustomerException(UUID customerId) {
        super("El cliente " + customerId + " está inactivo y no puede agregarse a una cuenta");
    }
}
