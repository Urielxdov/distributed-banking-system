package com.banking.banking.account.domain.account;

/** Formato del número de cuenta: 18 dígitos, rellenos con ceros a la izquierda. */
public final class AccountNumber {

    private static final int LENGTH = 18;

    private AccountNumber() {
    }

    public static String from(long sequence) {
        return String.format("%0" + LENGTH + "d", sequence);
    }
}
