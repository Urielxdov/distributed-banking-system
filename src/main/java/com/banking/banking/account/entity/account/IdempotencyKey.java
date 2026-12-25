package com.banking.banking.account.entity.account;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Intento de apertura de cuenta. Las filas se insertan con
 * {@code IdempotencyKeyRepository.claim}, que además deja que la base resuelva las peticiones simultáneas.
 */
@Entity
@Table(name = "idempotency_keys")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IdempotencyKey {
    @Id
    @Column(name = "idempotency_key", comment = "Identificador del intento, generado por quien llama")
    private UUID idempotencyKey;

    @Column(name = "customer_id", nullable = false, updatable = false, comment = "Cliente de la peticion original")
    private UUID customerId;

    @Column(name = "account_type_id", nullable = false, updatable = false, comment = "Tipo de cuenta de la peticion original")
    private UUID accountTypeId;

    @Column(name = "currency_id", nullable = false, updatable = false, comment = "Moneda de la peticion original")
    private UUID currencyId;

    @Column(name = "account_id", comment = "Cuenta creada por este intento")
    private UUID accountId;

    @Column(name = "created_at", nullable = false, updatable = false, comment = "Momento del primer intento")
    private LocalDateTime createdAt;

    public void assignAccount(UUID accountId) {
        this.accountId = accountId;
    }
}
