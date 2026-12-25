package com.banking.banking.account.repository.account;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class AccountNumberSequenceTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void cadaLlamadaEntregaUnNumeroMayor() {
        long first = accountRepository.nextAccountNumber();
        long second = accountRepository.nextAccountNumber();

        assertTrue(second > first);
    }
}
