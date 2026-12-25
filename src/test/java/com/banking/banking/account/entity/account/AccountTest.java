package com.banking.banking.account.entity.account;

import com.banking.banking.account.domain.exception.account.ClosedAccountException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    private static Account account(AccountStatus status) {
        return new Account("000000000000000001", null, null, BigDecimal.ZERO, BigDecimal.ZERO, status);
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = {"BLOCKED", "FROZEN"})
    void cambiaEntreEstadosAbiertosSinFechaDeCierre(AccountStatus status) {
        Account account = account(AccountStatus.ACTIVE);

        account.changeStatus(status);
        assertEquals(status, account.getStatus());
        assertNull(account.getClosedAt());

        account.changeStatus(AccountStatus.ACTIVE);
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
    }

    @Test
    void alCerrarRegistraLaFechaDeCierre() {
        Account account = account(AccountStatus.ACTIVE);

        account.changeStatus(AccountStatus.CLOSED);

        assertNotNull(account.getClosedAt());
        assertEquals(account.getClosedAt(), account.getUpdatedAt());
    }

    @Test
    void cerrarDosVecesConservaLaPrimeraFecha() {
        Account account = account(AccountStatus.ACTIVE);
        account.changeStatus(AccountStatus.CLOSED);
        var closedAt = account.getClosedAt();

        account.changeStatus(AccountStatus.CLOSED);

        assertEquals(closedAt, account.getClosedAt());
    }

    @ParameterizedTest
    @EnumSource(value = AccountStatus.class, names = "CLOSED", mode = EnumSource.Mode.EXCLUDE)
    void unaCuentaCerradaNoCambiaDeEstado(AccountStatus status) {
        Account account = account(AccountStatus.ACTIVE);
        account.changeStatus(AccountStatus.CLOSED);

        assertThrows(ClosedAccountException.class, () -> account.changeStatus(status));
        assertEquals(AccountStatus.CLOSED, account.getStatus());
    }
}
