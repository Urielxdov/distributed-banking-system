package com.banking.banking.account.entity.currency;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "currency", check = @CheckConstraint(name = "ck_currency_decimal_places", constraint = "decimal_places between 0 and 4"))
@Getter
@Setter
@NoArgsConstructor
public class Currency {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "currency_id")
    @Setter(AccessLevel.NONE)
    private UUID currencyId;

    @Column(name = "code", length = 3, unique = true, nullable = false, comment = "Indica el tipo de moneda")
    private String code;

    @Column(name = "name", length = 50, nullable = false, comment = "Nombre de la moneda")
    private String name;

    @Column(name = "symbol", length = 5, nullable = false, comment = "Simbolo de la moneda")
    private String symbol;

    @Column(name = "decimal_places", nullable = false, comment = "Decimales que debe de mostrar la moneda")
    private Short decimalPlaces;

    public Currency(
            String code,
            String name,
            String symbol,
            Short decimalPlaces
    ) {
        this.code = code;
        this.name = name;
        this.symbol = symbol;
        this.decimalPlaces = decimalPlaces;
    }
}
