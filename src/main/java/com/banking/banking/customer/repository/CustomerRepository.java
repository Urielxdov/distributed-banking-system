package com.banking.banking.customer.repository;

import com.banking.banking.customer.entity.Customer;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Un cliente nunca se elimina (solo se pasa a INACTIVE), por eso no extiende JpaRepository:
 * así el repositorio no expone ningún delete.
 */
public interface CustomerRepository extends Repository<Customer, UUID> {

    Optional<Customer> findById(UUID id);

    <S extends Customer> S saveAndFlush(S customer);

    boolean existsByEmail(String email);

    boolean existsByCurp(String curp);

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByCurp(String curp);

    /** Devuelve una lista porque el RFC no es único en la tabla. */
    List<Customer> findByRfc(String rfc);
}
