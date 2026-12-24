package com.banking.banking.customer.service;

import com.banking.banking.customer.domain.CustomerRules;
import com.banking.banking.customer.domain.exception.CustomerNotFoundException;
import com.banking.banking.customer.domain.exception.DuplicateCustomerException;
import com.banking.banking.customer.domain.exception.EmptyUpdateException;
import com.banking.banking.customer.domain.exception.InvalidSearchException;
import com.banking.banking.customer.dto.CreateCustomerDTO;
import com.banking.banking.customer.dto.CustomerResponseDTO;
import com.banking.banking.customer.dto.CustomerSearchDTO;
import com.banking.banking.customer.dto.UpdateCustomerDTO;
import com.banking.banking.customer.entity.Customer;
import com.banking.banking.customer.entity.StatusCustomer;
import com.banking.banking.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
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

    /**
     * Actualización parcial. Rechaza la petición si no trae ningún dato; los campos null o iguales
     * al valor actual se ignoran, y si ninguno cambia no se guarda nada ni se toca updatedAt.
     */
    @Transactional
    public CustomerResponseDTO update(UUID id, UpdateCustomerDTO request) {
        boolean empty = Stream.of(request.firstName(), request.lastName(), request.birthDate(), request.email(),
                        request.phone(), request.curp(), request.rfc(), request.street(), request.city(),
                        request.state(), request.postalCode(), request.country(), request.status())
                .allMatch(Objects::isNull);
        if (empty) {
            throw new EmptyUpdateException();
        }

        Customer customer = customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));

        // Se normaliza igual que en el alta para comparar contra lo guardado.
        String email = normalized(request.email(), CustomerRules::validateEmail);
        String curp = normalized(request.curp(), CustomerRules::validateCurp);
        String phone = normalized(request.phone(), CustomerRules::validatePhone);
        String rfc = normalized(request.rfc(), CustomerRules::validateRfc);

        if (isChange(email, customer.getEmail()) && customerRepository.existsByEmail(email)) {
            throw new DuplicateCustomerException("email", "Ya existe un cliente con ese correo");
        }
        if (isChange(curp, customer.getCurp()) && customerRepository.existsByCurp(curp)) {
            throw new DuplicateCustomerException("curp", "Ya existe un cliente con esa CURP");
        }

        boolean changed = false;
        changed |= change(email, customer.getEmail(), customer::setEmail);
        changed |= change(curp, customer.getCurp(), customer::setCurp);
        changed |= change(phone, customer.getPhone(), customer::setPhone);
        changed |= change(rfc, customer.getRfc(), customer::setRfc);
        changed |= change(request.firstName(), customer.getFirstName(), customer::setFirstName);
        changed |= change(request.lastName(), customer.getLastName(), customer::setLastName);
        changed |= change(request.birthDate(), customer.getBirthDate(), customer::setBirthDate);
        changed |= change(request.street(), customer.getStreet(), customer::setStreet);
        changed |= change(request.city(), customer.getCity(), customer::setCity);
        changed |= change(request.state(), customer.getState(), customer::setState);
        changed |= change(request.postalCode(), customer.getPostalCode(), customer::setPostalCode);
        changed |= change(request.country(), customer.getCountry(), customer::setCountry);
        changed |= change(request.status(), customer.getStatus(), customer::setStatus);

        if (!changed) {
            return CustomerResponseDTO.from(customer);
        }
        customer.setUpdatedAt(LocalDate.now());
        return CustomerResponseDTO.from(customerRepository.saveAndFlush(customer));
    }

    /**
     * Baja lógica: el cliente nunca se borra, solo pasa a INACTIVE. Es idempotente: si ya estaba
     * inactivo no se guarda nada ni se toca updatedAt. Para reactivarlo se usa el PATCH con status.
     */
    @Transactional
    public CustomerResponseDTO deactivate(UUID id) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
        if (!change(StatusCustomer.INACTIVE, customer.getStatus(), customer::setStatus)) {
            return CustomerResponseDTO.from(customer);
        }
        customer.setUpdatedAt(LocalDate.now());
        return CustomerResponseDTO.from(customerRepository.saveAndFlush(customer));
    }

    private static String normalized(String value, UnaryOperator<String> rule) {
        return value == null ? null : rule.apply(value);
    }

    private static <T> boolean isChange(T value, T current) {
        return value != null && !value.equals(current);
    }

    /** Aplica el valor solo si llegó y difiere del actual; indica si hubo cambio. */
    private static <T> boolean change(T value, T current, Consumer<T> setter) {
        if (!isChange(value, current)) {
            return false;
        }
        setter.accept(value);
        return true;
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
