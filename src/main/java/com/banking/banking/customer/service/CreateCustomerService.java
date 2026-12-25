package com.banking.banking.customer.service;

import com.banking.banking.customer.domain.exception.DuplicateCurpException;
import com.banking.banking.customer.domain.exception.DuplicateEmailException;
import com.banking.banking.customer.domain.exception.DuplicateRfcException;
import com.banking.banking.customer.dto.CreateCustomerDTO;
import com.banking.banking.customer.dto.CustomerResponseDTO;
import com.banking.banking.customer.entity.Customer;
import com.banking.banking.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateCustomerService {

    private final CustomerRepository customerRepository;

    public CreateCustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponseDTO execute(CreateCustomerDTO dto) {
        // El constructor valida y normaliza correo, teléfono, CURP y RFC.
        Customer customer = new Customer(dto.firstName(), dto.lastName(), dto.birthDate(), dto.email(), dto.phone(),
                dto.curp(), dto.rfc(), dto.street(), dto.city(), dto.state(), dto.postalCode(), dto.country());

        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new DuplicateEmailException();
        }
        if (customerRepository.existsByCurp(customer.getCurp())) {
            throw new DuplicateCurpException();
        }
        if (customerRepository.existsByRfc(customer.getRfc())) {
            throw new DuplicateRfcException();
        }
        return CustomerResponseDTO.from(customerRepository.saveAndFlush(customer));
    }
}
