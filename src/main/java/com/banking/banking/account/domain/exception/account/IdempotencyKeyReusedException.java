package com.banking.banking.account.domain.exception.account;

import java.util.UUID;

public class IdempotencyKeyReusedException extends RuntimeException {

    public IdempotencyKeyReusedException(UUID key) {
        super("La Idempotency-Key " + key + " ya se usó con datos distintos");
    }
}
