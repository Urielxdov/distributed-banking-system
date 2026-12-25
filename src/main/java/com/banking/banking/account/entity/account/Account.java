package com.banking.banking.account.entity.account;

import com.banking.banking.account.domain.exception.account.ClosedAccountException;
import com.banking.banking.account.entity.accounttype.AccountTypes;
import com.banking.banking.account.entity.currency.Currency;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "account", check = @CheckConstraint(name = "ck_account_closed_at", constraint = "closed_at >= opened_at"))
@Getter
@Setter
@NoArgsConstructor
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "account_id")
    @Setter(AccessLevel.NONE)
    private UUID accountId;

    @Column(name = "account_number", length = 20, unique = true, nullable = false, updatable = false, comment = "Numero de cuenta")
    private String accountNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_type_id", nullable = false, comment = "Llave foranea para el tipo de cuenta")
    private AccountTypes accountType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "currency_id", nullable = false, comment = "Llave foranea para el tipo de moneda")
    private Currency currency;

    @Column(name = "balance", nullable = false, precision = 19, scale = 4, comment = "Balance contable total de la cuenta")
    private BigDecimal balance;

    @Column(name = "available_balance", nullable = false, precision = 19, scale = 4, comment = "Saldo disponible para retirar, tranferir o gastar")
    private BigDecimal availableBalance;

    @Setter(AccessLevel.NONE)
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false, comment = "Estado de la cuenta")
    private AccountStatus status;

    @Column(name = "opened_at", nullable = false, comment = "Fecha de creacion de la cuenta")
    private LocalDateTime openedAt;

    @Setter(AccessLevel.NONE)
    @Column(name = "closed_at", nullable = true, comment = "Fecha de cierre de la cuenta")
    private LocalDateTime closedAt;

    @Column(name = "created_at", nullable = false, updatable = false, comment = "Fecha de creacion de la cuenta")
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false, comment = "Fecha de actualizacion de la cuenta")
    private LocalDateTime updatedAt;

    public Account(
            String accountNumber,
            AccountTypes accountType,
            Currency currency,
            BigDecimal balance,
            BigDecimal availableBalance,
            AccountStatus status
    ) {
        LocalDateTime now = LocalDateTime.now();
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.currency = currency;
        this.balance = balance;
        this.availableBalance = availableBalance;
        this.status = status;
        this.openedAt = now;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /** CLOSED es definitivo y registra closedAt. Repetir el estado actual no cambia nada. */
    public void changeStatus(AccountStatus newStatus) {
        if (status == newStatus) {
            return;
        }
        if (status == AccountStatus.CLOSED) {
            throw new ClosedAccountException(accountId);
        }
        LocalDateTime now = LocalDateTime.now();
        status = newStatus;
        updatedAt = now;
        if (newStatus == AccountStatus.CLOSED) {
            closedAt = now;
        }
    }
}
