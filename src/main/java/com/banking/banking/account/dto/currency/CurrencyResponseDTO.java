package com.banking.banking.account.dto.currency;

import java.util.UUID;

public record CurrencyResponseDTO(
        UUID currencyId,
        String code,
        String name,
        String symbol,
        Short decimalPlaces
) {
}
