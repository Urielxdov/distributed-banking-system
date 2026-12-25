package com.banking.banking.account.dto.currency;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCurrencyDTO(
        @NotNull(message = "El código es obligatorio")
        @Pattern(regexp = "[A-Za-z]{3}", message = "El código debe tener 3 letras")
        String code,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre admite máximo 50 caracteres")
        String name,

        @NotBlank(message = "El símbolo es obligatorio")
        @Size(max = 5, message = "El símbolo admite máximo 5 caracteres")
        String symbol,

        @NotNull(message = "Los decimales son obligatorios")
        @Min(value = 0, message = "Los decimales no pueden ser menos de 0")
        @Max(value = 4, message = "Los decimales no pueden ser más de 4")
        Short decimalPlaces
) {
}
