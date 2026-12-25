package com.banking.banking.account.entity.accounttype;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "account_types", check = @CheckConstraint(name = "ck_account_types_minimum_balance", constraint = "minimum_balance >= 0"))
@Getter
@Setter
@NoArgsConstructor

public class AccountTypes {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "account_type_id")
    @Setter(AccessLevel.NONE)
    private UUID accountTypeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "code", length = 30, unique = true, nullable = false, comment = "Productos bancarios")
    private AccountTypeCode code;

    @Column(name = "name", length = 80, nullable = false, comment = "Nombre de la cuenta")
    private String name;

    @Column(name = "description", length = 255, nullable = true, comment = "Descripcion para el proposito de este tipo de cuentas")
    private String description;

    @Column(name = "minimum_balance", nullable = false, precision = 19, scale = 4, comment = "Balance minimo que debe de haber en el tipo de producto")
    private BigDecimal minimumBalance;

    @Column(name = "allows_overdraft", nullable = false, comment = "Indica si la cuenta permite tener saldo negativo")
    private boolean allowsOverdraft;

    @Column(name = "created_at", nullable = false, updatable = false, comment = "Fecha de creacion de la cuenta")
    private LocalDateTime createdAt;

    public AccountTypes(
            AccountTypeCode code,
            String name,
            String description,
            BigDecimal minimumBalance,
            boolean allowsOverdraft
    ) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.minimumBalance = minimumBalance;
        this.allowsOverdraft = allowsOverdraft;
        this.createdAt = LocalDateTime.now();
    }
}
