package com.banking.banking.account.domain.exception.account;

import com.banking.banking.account.entity.account.AccountStatus;

import java.util.UUID;

public class AccountNotOperableException extends RuntimeException {

    public AccountNotOperableException(UUID id, AccountStatus status) {
        super("La cuenta " + id + " no admite cotitulares porque está en estado " + status);
    }
}
