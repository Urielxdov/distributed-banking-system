package com.banking.banking.account.dto.currency;

import java.util.List;

public record CurrencyListResponseDTO(
        List<CurrencyResponseDTO> currencies
) {
}
