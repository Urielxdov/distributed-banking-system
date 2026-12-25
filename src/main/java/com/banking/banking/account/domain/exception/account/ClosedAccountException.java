package com.banking.banking.account.domain.exception.account;

import java.util.UUID;

public class ClosedAccountException extends RuntimeException {

    public ClosedAccountException(UUID id) {
        super("La cuenta " + id + " está cerrada y no puede cambiar de estado");
    }
}
