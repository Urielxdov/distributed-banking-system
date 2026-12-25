package com.banking.banking.account.service.account;

import com.banking.banking.account.service.accountholder.CreateAccountHoldersService;
import com.banking.banking.account.domain.account.AccountNumber;
import com.banking.banking.account.domain.exception.accounttype.AccountTypeNotFoundException;
import com.banking.banking.account.domain.exception.currency.CurrencyNotFoundException;
import com.banking.banking.account.domain.exception.account.IdempotencyKeyReusedException;
import com.banking.banking.account.domain.exception.account.InactiveCustomerException;
import com.banking.banking.account.dto.account.CreateAccountDTO;
import com.banking.banking.account.dto.account.AccountResponseDTO;
import com.banking.banking.account.entity.account.Account;
import com.banking.banking.account.entity.account.AccountStatus;
import com.banking.banking.account.entity.accounttype.AccountTypes;
import com.banking.banking.account.entity.currency.Currency;
import com.banking.banking.account.entity.accountholder.HolderType;
import com.banking.banking.account.entity.account.IdempotencyKey;
import com.banking.banking.account.mapper.account.AccountMapper;
import com.banking.banking.account.repository.account.AccountRepository;
import com.banking.banking.account.repository.accounttype.AccountTypesRepository;
import com.banking.banking.account.repository.currency.CurrencyRepository;
import com.banking.banking.account.repository.account.IdempotencyKeyRepository;
import com.banking.banking.customer.domain.exception.CustomerNotFoundException;
import com.banking.banking.customer.entity.Customer;
import com.banking.banking.customer.entity.StatusCustomer;
import com.banking.banking.customer.repository.CustomerRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class CreateAccountService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final AccountTypesRepository accountTypesRepository;
    private final CurrencyRepository currencyRepository;

    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final CreateAccountHoldersService createAccountHoldersService;

    public CreateAccountService(CustomerRepository customerRepository, AccountRepository accountRepository, AccountTypesRepository accountTypesRepository, CurrencyRepository currencyRepository, IdempotencyKeyRepository idempotencyKeyRepository, CreateAccountHoldersService createAccountHoldersService) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.accountTypesRepository = accountTypesRepository;
        this.currencyRepository = currencyRepository;
        this.idempotencyKeyRepository = idempotencyKeyRepository;
        this.createAccountHoldersService = createAccountHoldersService;
    }

    @Transactional
    public AccountResponseDTO execute (UUID idempotencyKey, CreateAccountDTO dto) {
        // Va primero: si algo falla después, el rollback también libera la key.
        boolean isNewAttempt = idempotencyKeyRepository.claim(
                idempotencyKey, dto.customerId(), dto.accountTypeId(), dto.currencyId(), LocalDateTime.now()) == 1;
        IdempotencyKey attempt = idempotencyKeyRepository.findById(idempotencyKey).orElseThrow();

        if (!isNewAttempt) {
            return previousResult(attempt, dto);
        }

        Customer customer = customerRepository.findById(dto.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(dto.customerId()));

        if (customer.getStatus() != StatusCustomer.ACTIVE) {
            throw new InactiveCustomerException(dto.customerId());
        }

        if (!accountTypesRepository.existsById(dto.accountTypeId())) {
            throw new AccountTypeNotFoundException(dto.accountTypeId());
        }

        if (!currencyRepository.existsById(dto.currencyId())) {
            throw new CurrencyNotFoundException(dto.currencyId());
        }

        Account account = accountRepository.save(createAccount(accountTypesRepository.getReferenceById(dto.accountTypeId()), currencyRepository.getReferenceById(dto.currencyId())));
        attempt.assignAccount(account.getAccountId());
        createAccountHoldersService.execute(account.getAccountId(), dto.customerId(), HolderType.PRIMARY);

        return AccountMapper.toResponse(account);
    }

    private AccountResponseDTO previousResult(IdempotencyKey attempt, CreateAccountDTO dto) {
        boolean sameRequest = attempt.getCustomerId().equals(dto.customerId())
                && attempt.getAccountTypeId().equals(dto.accountTypeId())
                && attempt.getCurrencyId().equals(dto.currencyId());

        if (!sameRequest) {
            throw new IdempotencyKeyReusedException(attempt.getIdempotencyKey());
        }

        Account account = accountRepository.findById(attempt.getAccountId()).orElseThrow();
        return AccountMapper.toResponse(account);
    }

    private Account createAccount(AccountTypes accountType, Currency currency) {
        // De manera inicial dejaremos los balances como 0.0
        String accountNumber = AccountNumber.from(accountRepository.nextAccountNumber());

        return new Account(accountNumber, accountType, currency, BigDecimal.ZERO, BigDecimal.ZERO, AccountStatus.ACTIVE);
    }
}
