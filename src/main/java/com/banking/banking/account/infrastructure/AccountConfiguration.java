package com.banking.banking.account.infrastructure;

import com.banking.banking.account.service.AccountService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Beans propios del módulo de cuentas. */
@Configuration
public class AccountConfiguration {

    @Bean
    public AccountService accountService() {
        return new AccountService();
    }
}
