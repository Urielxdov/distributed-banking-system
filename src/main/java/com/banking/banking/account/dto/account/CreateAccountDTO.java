package com.banking.banking.account.dto.account;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Datos para abrir una cuenta. El número de cuenta, los saldos, el estado y las fechas los asigna el
 * servidor, por eso no se reciben del cliente.
 */
public record CreateAccountDTO(
        @NotNull(message = "El cliente es obligatorio")
        UUID customerId,

        @NotNull(message = "El tipo de cuenta es obligatorio")
        UUID accountTypeId,

        @NotNull(message = "La moneda es obligatoria")
        UUID currencyId
) {
}
