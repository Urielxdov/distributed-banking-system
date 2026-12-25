package com.banking.banking.account.controller.accounttype;

import com.banking.banking.account.dto.accounttype.AccountTypeResponseDTO;
import com.banking.banking.account.dto.accounttype.CreateAccountTypeDTO;
import com.banking.banking.account.service.accounttype.CreateAccountTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/account-type/")
@RequiredArgsConstructor
public class AccountTypeController {
    private final CreateAccountTypeService createAccountTypeService;

    @PostMapping("create")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountTypeResponseDTO create(
            @Valid @RequestBody CreateAccountTypeDTO dto
            ) {
        return createAccountTypeService.execute(dto);
    }
}
