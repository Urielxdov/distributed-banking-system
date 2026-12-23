package com.banking.banking.account.infrastructure;

import com.banking.banking.account.repository.CustomerRepository;
import com.banking.banking.account.service.CustomerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Beans propios del módulo de cuentas. */
@Configuration
public class AccountConfiguration {

    @Bean
    public CustomerService customerService(CustomerRepository customerRepository) {
        return new CustomerService(customerRepository);
    }
}
