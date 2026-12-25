package com.banking.banking.account.mapper.currency;

import com.banking.banking.account.dto.currency.CurrencyResponseDTO;
import com.banking.banking.account.entity.currency.Currency;

public final class CurrencyMapper {

    private CurrencyMapper() {
    }

    public static CurrencyResponseDTO toResponse(Currency currency) {
        return new CurrencyResponseDTO(
                currency.getCurrencyId(),
                currency.getCode(),
                currency.getName(),
                currency.getSymbol(),
                currency.getDecimalPlaces()
        );
    }
}
