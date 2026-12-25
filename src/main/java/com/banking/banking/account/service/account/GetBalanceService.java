package com.banking.banking.account.service.account;

import com.banking.banking.account.domain.exception.account.AccountNotFoundException;
import com.banking.banking.account.repository.account.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetBalanceService {

    private final AccountRepository accountRepository;

    public BigDecimal execute(UUID accountId) {
        return accountRepository.getAvailableBalanceById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
