package com.banking.banking.account.repository.accountholder;

import com.banking.banking.account.entity.accountholder.AccountHolders;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AccountHoldersRepository extends Repository<AccountHolders, UUID> {

    AccountHolders save(AccountHolders accountHolder);

    /** Cuenta tanto al titular como a los cotitulares. */
    boolean existsByAccountAccountIdAndCustomerClientId(UUID accountId, UUID customerId);

    @Query("select h.account.accountId from AccountHolders h where h.customer.clientId = :customerId")
    List<UUID> findAccountIdsByCustomerId(@Param("customerId") UUID customerId);
}
