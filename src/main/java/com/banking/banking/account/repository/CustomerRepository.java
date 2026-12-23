package com.banking.banking.account.repository;

import com.banking.banking.account.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    boolean existsByEmail(String email);

    boolean existsByCurp(String curp);

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByCurp(String curp);

    /** Devuelve una lista porque el RFC no es único en la tabla. */
    List<Customer> findByRfc(String rfc);
}
