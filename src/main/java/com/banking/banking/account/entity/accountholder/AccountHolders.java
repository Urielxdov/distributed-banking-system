package com.banking.banking.account.entity.accountholder;

import com.banking.banking.account.entity.account.Account;
import com.banking.banking.customer.entity.Customer;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Relación entre cuentas y clientes. Una cuenta puede tener un titular y varios cotitulares, y un
 * cliente no se repite en la misma cuenta. El límite de un solo PRIMARY por cuenta está en schema.sql.
 */
@Entity
@Table(name = "account_holders",
        uniqueConstraints = @UniqueConstraint(name = "uk_account_holders_account_customer",
                columnNames = {"account_id", "customer_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountHolders {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "account_holders_id")
    private UUID accountHoldersId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false, updatable = false, comment = "Llave foranea para relacionar una cuenta")
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, updatable = false, comment = "Llave foranea del cliente propietario de la cuenta")
    private Customer customer;

    @Enumerated(EnumType.STRING)
    @Column(name = "holder_type", length = 20, nullable = false, comment = "Para identificar si es el titular o algun otro tipo de propietario")
    private HolderType holderType;

    @Column(name = "joined_at", nullable = false, updatable = false, comment = "Momento en el que se hizo la relacion")
    private LocalDateTime joinedAt;

    public AccountHolders(Account account, Customer customer, HolderType holderType) {
        this.account = account;
        this.customer = customer;
        this.holderType = holderType;
        this.joinedAt = LocalDateTime.now();
    }
}
