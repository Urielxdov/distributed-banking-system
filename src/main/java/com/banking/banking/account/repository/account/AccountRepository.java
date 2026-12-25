package com.banking.banking.account.repository.account;

import com.banking.banking.account.entity.account.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {

    /** Cada llamada entrega un valor distinto, incluso con altas simultáneas. */
    @Query(value = "select nextval('account_number_seq')", nativeQuery = true)
    long nextAccountNumber();

    /** Cuentas donde el cliente es titular o cotitular. */
    @Query("""
            select a from Account a
            where a.accountId in (
                select h.account.accountId from AccountHolders h where h.customer.clientId = :customerId)
            """)
    Page<Account> findByCustomerId(@Param("customerId") UUID customerId, Pageable pageable);

    @Query("select a.availableBalance from Account a where a.accountId = :accountId")
    Optional<BigDecimal> getAvailableBalanceById(@Param("accountId") UUID accountId);

}
