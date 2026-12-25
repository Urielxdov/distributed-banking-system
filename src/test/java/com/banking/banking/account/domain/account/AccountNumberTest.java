package com.banking.banking.account.domain.account;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountNumberTest {

    @Test
    void rellenaConCerosHasta18Digitos() {
        assertEquals("000000000000000001", AccountNumber.from(1));
        assertEquals("000000000000012345", AccountNumber.from(12345));
    }
}
