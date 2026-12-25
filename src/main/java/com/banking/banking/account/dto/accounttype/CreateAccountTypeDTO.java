package com.banking.banking.account.dto.accounttype;

import com.banking.banking.account.entity.accounttype.AccountTypeCode;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateAccountTypeDTO(
        @NotNull(message = "El código es obligatorio")
        AccountTypeCode code,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre admite máximo 80 caracteres")
        String name,

        @Size(max = 255, message = "La descripción admite máximo 255 caracteres")
        String description,

        @NotNull(message = "El saldo mínimo es obligatorio")
        @PositiveOrZero(message = "El saldo mínimo no puede ser negativo")
        @Digits(integer = 15, fraction = 4, message = "El saldo mínimo admite 15 enteros y 4 decimales")
        BigDecimal minimunBalance,

        boolean allowsOverdraft
) {
}
