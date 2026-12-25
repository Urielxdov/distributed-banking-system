package com.banking.banking.account.domain.exception.accountholder;

import java.util.UUID;

public class DuplicateAccountHolderException extends RuntimeException {

    public DuplicateAccountHolderException(UUID accountId, UUID customerId) {
        super("El cliente " + customerId + " ya está en la cuenta " + accountId);
    }
}
