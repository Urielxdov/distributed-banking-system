package com.banking.banking.account.service.accountholder;

import com.banking.banking.account.domain.exception.account.AccountNotFoundException;
import com.banking.banking.account.domain.exception.account.AccountNotOperableException;
import com.banking.banking.account.domain.exception.account.InactiveCustomerException;
import com.banking.banking.account.domain.exception.accountholder.DuplicateAccountHolderException;
import com.banking.banking.account.dto.accountholder.AccountHolderResponseDTO;
import com.banking.banking.account.entity.account.Account;
import com.banking.banking.account.entity.account.AccountStatus;
import com.banking.banking.account.entity.accountholder.AccountHolders;
import com.banking.banking.account.entity.accountholder.HolderType;
import com.banking.banking.account.repository.accountholder.AccountHoldersRepository;
import com.banking.banking.account.repository.account.AccountRepository;
import com.banking.banking.customer.domain.exception.CustomerNotFoundException;
import com.banking.banking.customer.entity.Customer;
import com.banking.banking.customer.entity.StatusCustomer;
import com.banking.banking.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateAccountHoldersService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountHoldersRepository accountHoldersRepository;


    public CreateAccountHoldersService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            AccountHoldersRepository accountHoldersRepository
    ) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.accountHoldersRepository = accountHoldersRepository;
    }


    @Transactional
    public AccountHolderResponseDTO execute(UUID accountId, UUID customerId, HolderType holderType) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        if(account.getStatus() == AccountStatus.BLOCKED || account.getStatus() == AccountStatus.CLOSED) {
            throw new AccountNotOperableException(accountId, account.getStatus());
        }
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        if(customer.getStatus() == StatusCustomer.INACTIVE) {
            throw new InactiveCustomerException(customerId);
        }
        if (accountHoldersRepository.existsByAccountAccountIdAndCustomerClientId(accountId, customerId)) {
            throw new DuplicateAccountHolderException(accountId, customerId);
        }
        AccountHolders holder = accountHoldersRepository.save(new AccountHolders(account, customer, holderType));

        return new AccountHolderResponseDTO(holder.getAccountHoldersId(), accountId, customerId,
                holder.getHolderType(), holder.getJoinedAt());
    }
}
