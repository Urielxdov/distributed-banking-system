package com.banking.banking.account.service.account;

import com.banking.banking.account.dto.account.AccountResponseDTO;
import com.banking.banking.account.mapper.account.AccountMapper;
import com.banking.banking.account.repository.account.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetAccountService {
    private final AccountRepository accountRepository;

    public Page<AccountResponseDTO> execute(UUID customerId, Pageable pageable) {
        return accountRepository.findByCustomerId(customerId, pageable)
                .map(AccountMapper::toResponse);
    }
}
