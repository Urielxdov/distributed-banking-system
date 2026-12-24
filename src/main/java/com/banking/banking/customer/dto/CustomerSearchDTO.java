package com.banking.banking.customer.dto;

import java.util.UUID;

/** Criterios de búsqueda; se debe enviar exactamente uno. */
public record CustomerSearchDTO(
        UUID id,
        String curp,
        String rfc,
        String email
) {
}
