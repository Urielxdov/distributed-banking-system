package com.banking.banking.customer.domain.exception;

/** Error base de las reglas de dominio del cliente. */
public abstract class InvalidCustomerDataException extends RuntimeException {

    private final String field;

    protected InvalidCustomerDataException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
