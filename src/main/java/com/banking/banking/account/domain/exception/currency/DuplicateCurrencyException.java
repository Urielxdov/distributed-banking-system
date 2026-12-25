package com.banking.banking.account.domain.exception.currency;

public class DuplicateCurrencyException extends RuntimeException {

    public DuplicateCurrencyException(String code) {
        super("Ya existe una moneda con el código " + code);
    }
}
