package com.banking.banking.account.repository.account;

import com.banking.banking.account.entity.account.IdempotencyKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKey, UUID> {

    /**
     * Reserva la key. Devuelve 1 si era nueva y 0 si ya existía. Si otra transacción la está
     * insertando en ese momento, espera a que termine.
     */
    @Modifying
    @Query(value = """
            insert into idempotency_keys (idempotency_key, customer_id, account_type_id, currency_id, created_at)
            values (:key, :customerId, :accountTypeId, :currencyId, :createdAt)
            on conflict (idempotency_key) do nothing
            """, nativeQuery = true)
    int claim(@Param("key") UUID key,
              @Param("customerId") UUID customerId,
              @Param("accountTypeId") UUID accountTypeId,
              @Param("currencyId") UUID currencyId,
              @Param("createdAt") LocalDateTime createdAt);
}
