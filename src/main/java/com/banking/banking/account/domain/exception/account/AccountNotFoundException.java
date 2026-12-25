package com.banking.banking.account.domain.exception.account;

import java.util.UUID;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(UUID id) {
        super("No existe una cuenta con el id " + id);
    }
}
