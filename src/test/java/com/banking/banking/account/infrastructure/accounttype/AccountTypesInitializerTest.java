package com.banking.banking.account.infrastructure.accounttype;

import com.banking.banking.account.entity.accounttype.AccountTypeCode;
import com.banking.banking.account.repository.accounttype.AccountTypesRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.DefaultApplicationArguments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class AccountTypesInitializerTest {

    @Autowired
    private AccountTypesRepository repository;

    @Autowired
    private AccountTypesInitializer initializer;

    @Test
    void insertsEveryTypeOnlyOnce() {
        initializer.run(new DefaultApplicationArguments());

        assertEquals(AccountTypeCode.values().length, repository.count());
        for (AccountTypeCode code : AccountTypeCode.values()) {
            assertTrue(repository.findByCode(code).isPresent());
        }
    }
}
