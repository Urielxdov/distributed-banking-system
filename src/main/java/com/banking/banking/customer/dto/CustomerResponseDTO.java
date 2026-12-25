package com.banking.banking.customer.dto;

import com.banking.banking.customer.entity.Customer;
import com.banking.banking.customer.entity.StatusCustomer;

import java.time.LocalDateTime;
import java.util.UUID;

/** Datos que se devuelven al cliente de la API; no incluye CURP ni RFC. */
public record CustomerResponseDTO(
        UUID clientId,
        String firstName,
        String lastName,
        String email,
        StatusCustomer status,
        LocalDateTime createdAt
) {
    public static CustomerResponseDTO from(Customer customer) {
        return new CustomerResponseDTO(
                customer.getClientId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getStatus(),
                customer.getCreatedAt());
    }
}
