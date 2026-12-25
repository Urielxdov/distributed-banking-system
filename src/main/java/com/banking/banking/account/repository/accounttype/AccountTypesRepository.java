package com.banking.banking.account.repository.accounttype;

import com.banking.banking.account.entity.accounttype.AccountTypeCode;
import com.banking.banking.account.entity.accounttype.AccountTypes;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AccountTypesRepository extends JpaRepository<AccountTypes, UUID> {

    Optional<AccountTypes> findByCode(AccountTypeCode code);
}
