package com.banking.banking.account.domain.exception.currency;

import java.util.UUID;

public class CurrencyNotFoundException extends RuntimeException {

    public CurrencyNotFoundException(UUID id) {
        super("No existe una moneda con el id " + id);
    }

    public CurrencyNotFoundException(String code) {
        super("No existe una moneda con el código " + code);
    }
}
