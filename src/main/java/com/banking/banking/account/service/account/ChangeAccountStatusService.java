package com.banking.banking.account.service.account;

import com.banking.banking.account.domain.exception.account.AccountNotFoundException;
import com.banking.banking.account.entity.account.Account;
import com.banking.banking.account.entity.account.AccountStatus;
import com.banking.banking.account.repository.account.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangeAccountStatusService {

    private final AccountRepository accountRepository;

    @Transactional
    public void execute(UUID accountId, AccountStatus status) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        account.changeStatus(status);
    }
}
