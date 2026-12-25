package com.banking.banking.account.domain.exception.accounttype;

import com.banking.banking.account.entity.accounttype.AccountTypeCode;

public class DuplicateAccountTypeException extends RuntimeException {

    public DuplicateAccountTypeException(AccountTypeCode code) {
        super("Ya existe un tipo de cuenta con el código " + code);
    }
}
