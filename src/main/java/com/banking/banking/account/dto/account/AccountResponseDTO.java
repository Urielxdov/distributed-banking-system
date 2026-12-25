package com.banking.banking.account.dto.account;

import java.util.UUID;

/** Cuenta abierta. Un reintento con la misma Idempotency-Key recibe la misma respuesta. */
public record AccountResponseDTO(
        UUID accountId,
        String accountNumber
) {
}
