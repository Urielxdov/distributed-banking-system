package com.banking.banking.customer.infrastructure;

import com.banking.banking.customer.repository.CustomerRepository;
import com.banking.banking.customer.service.CustomerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Beans propios del módulo de clientes. */
@Configuration
public class CustomerConfiguration {

    @Bean
    public CustomerService customerService(CustomerRepository customerRepository) {
        return new CustomerService(customerRepository);
    }
}
