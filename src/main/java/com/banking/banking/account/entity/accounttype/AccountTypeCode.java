package com.banking.banking.account.entity.accounttype;

import java.math.BigDecimal;

/**
 * Catálogo de tipos de cuenta. Es la fuente de verdad: al arrancar se inserta en
 * {@code account_types} cada constante que todavía no exista.
 */
public enum AccountTypeCode {
    SAVINGS("Cuenta de ahorro", BigDecimal.ZERO, false),
    CHECKING("Cuenta corriente", BigDecimal.ZERO, false),
    PAYROLL("Cuenta de nómina", BigDecimal.ZERO, false);

    private final String description;
    private final BigDecimal minimumBalance;
    private final boolean allowsOverdraft;

    AccountTypeCode(String description, BigDecimal minimumBalance, boolean allowsOverdraft) {
        this.description = description;
        this.minimumBalance = minimumBalance;
        this.allowsOverdraft = allowsOverdraft;
    }

    public String description() {
        return description;
    }

    public BigDecimal minimumBalance() {
        return minimumBalance;
    }

    public boolean allowsOverdraft() {
        return allowsOverdraft;
    }
}
