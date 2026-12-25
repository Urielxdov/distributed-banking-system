package com.banking.banking.account.domain.exception.accounttype;

import java.util.UUID;

public class AccountTypeNotFoundException extends RuntimeException {

    public AccountTypeNotFoundException(UUID id) {
        super("No existe un tipo de cuenta con el id " + id);
    }
}
