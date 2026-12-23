package com.banking.banking.account.service;

import com.banking.banking.account.domain.CustomerRules;
import com.banking.banking.account.domain.exception.DuplicateCustomerException;
import com.banking.banking.account.domain.exception.InvalidSearchException;
import com.banking.banking.account.dto.CreateCustomerDTO;
import com.banking.banking.account.dto.CustomerResponseDTO;
import com.banking.banking.account.dto.CustomerSearchDTO;
import com.banking.banking.account.entity.Customer;
import com.banking.banking.account.entity.StatusCustomer;
import com.banking.banking.account.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponseDTO create(CreateCustomerDTO request) {
        LocalDate today = LocalDate.now();
        // El constructor valida y normaliza correo, teléfono, CURP y RFC.
        Customer customer = new Customer(
                request.firstName(),
                request.lastName(),
                request.birthDate(),
                request.email(),
                request.phone(),
                request.curp(),
                request.rfc(),
                request.street(),
                request.city(),
                request.state(),
                request.postalCode(),
                request.country(),
                request.status() == null ? StatusCustomer.ACTIVE : request.status(),
                today,
                today);

        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new DuplicateCustomerException("email", "Ya existe un cliente con ese correo");
        }
        if (customerRepository.existsByCurp(customer.getCurp())) {
            throw new DuplicateCustomerException("curp", "Ya existe un cliente con esa CURP");
        }
        return CustomerResponseDTO.from(customerRepository.saveAndFlush(customer));
    }

    /** Busca por un solo criterio; devuelve una lista vacía si no hay coincidencias. */
    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> search(CustomerSearchDTO criteria) {
        long provided = Stream.of(criteria.id(), criteria.curp(), criteria.rfc(), criteria.email())
                .filter(Objects::nonNull)
                .count();
        if (provided != 1) {
            throw new InvalidSearchException("Envía exactamente un criterio de búsqueda: id, curp, rfc o email");
        }
        return findCustomers(criteria).stream().map(CustomerResponseDTO::from).toList();
    }

    /** Normaliza el criterio igual que en el alta para que coincida con lo guardado. */
    private List<Customer> findCustomers(CustomerSearchDTO criteria) {
        if (criteria.id() != null) {
            return customerRepository.findById(criteria.id()).stream().toList();
        }
        if (criteria.curp() != null) {
            return customerRepository.findByCurp(CustomerRules.validateCurp(criteria.curp())).stream().toList();
        }
        if (criteria.rfc() != null) {
            return customerRepository.findByRfc(CustomerRules.validateRfc(criteria.rfc()));
        }
        return customerRepository.findByEmail(CustomerRules.validateEmail(criteria.email())).stream().toList();
    }
}
