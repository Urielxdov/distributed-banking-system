package com.banking.banking.account.infrastructure.accounttype;

import com.banking.banking.account.entity.accounttype.AccountTypeCode;
import com.banking.banking.account.entity.accounttype.AccountTypes;
import com.banking.banking.account.repository.accounttype.AccountTypesRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Inserta los tipos de cuenta que falten. Los que ya existen no se modifican. */
@Component
public class AccountTypesInitializer implements ApplicationRunner {

    private final AccountTypesRepository repository;

    public AccountTypesInitializer(AccountTypesRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (AccountTypeCode code : AccountTypeCode.values()) {
            if (repository.findByCode(code).isEmpty()) {
                repository.save(new AccountTypes(
                        code,
                        code.description(),
                        code.description(),
                        code.minimumBalance(),
                        code.allowsOverdraft()));
            }
        }
    }
}
