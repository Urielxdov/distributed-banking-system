package com.banking.banking.customer.dto;

import com.banking.banking.customer.entity.StatusCustomer;

import java.time.LocalDate;

/** Actualización parcial: los campos ausentes o null no se modifican. */
public record UpdateCustomerDTO(
        String firstName,
        String lastName,
        LocalDate birthDate,
        String email,
        String phone,
        String curp,
        String rfc,
        String street,
        String city,
        String state,
        String postalCode,
        String country,
        StatusCustomer status
) {
}
