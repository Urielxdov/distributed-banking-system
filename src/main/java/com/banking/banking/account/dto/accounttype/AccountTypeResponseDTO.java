package com.banking.banking.account.dto.accounttype;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountTypeResponseDTO(
        UUID accountTypeId,
        String name,
        String description,
        BigDecimal minimumBalance,
        boolean allowsOverdraft
) {
}
