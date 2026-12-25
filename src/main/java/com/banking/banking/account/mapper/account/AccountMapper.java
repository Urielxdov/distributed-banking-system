package com.banking.banking.account.mapper.account;

import com.banking.banking.account.dto.account.AccountResponseDTO;
import com.banking.banking.account.entity.account.Account;

public final class AccountMapper {

    private AccountMapper() {
    }

    public static AccountResponseDTO toResponse(Account account) {
        return new AccountResponseDTO(account.getAccountId(), account.getAccountNumber());
    }
}
