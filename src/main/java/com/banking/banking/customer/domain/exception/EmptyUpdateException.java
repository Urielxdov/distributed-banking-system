package com.banking.banking.customer.domain.exception;

public class EmptyUpdateException extends InvalidCustomerDataException {

    public EmptyUpdateException() {
        super("update", "Envía al menos un dato para actualizar");
    }
}
