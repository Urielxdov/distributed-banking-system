package com.banking.banking.account.service.accounttype;

import com.banking.banking.account.domain.exception.accounttype.DuplicateAccountTypeException;
import com.banking.banking.account.dto.accounttype.AccountTypeResponseDTO;
import com.banking.banking.account.dto.accounttype.CreateAccountTypeDTO;
import com.banking.banking.account.entity.accounttype.AccountTypes;
import com.banking.banking.account.repository.accounttype.AccountTypesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateAccountTypeService {

    private final AccountTypesRepository accountTypesRepository;

    public CreateAccountTypeService(AccountTypesRepository accountTypesRepository) {
        this.accountTypesRepository = accountTypesRepository;
    }

    @Transactional
    public AccountTypeResponseDTO execute(CreateAccountTypeDTO dto) {
        if (accountTypesRepository.findByCode(dto.code()).isPresent()) {
            throw new DuplicateAccountTypeException(dto.code());
        }

        AccountTypes accountType = accountTypesRepository.saveAndFlush(new AccountTypes(
                dto.code(), dto.name(), dto.description(), dto.minimunBalance(), dto.allowsOverdraft()));

        return new AccountTypeResponseDTO(accountType.getAccountTypeId(), accountType.getName(),
                accountType.getDescription(), accountType.getMinimumBalance(), accountType.isAllowsOverdraft());
    }
}
