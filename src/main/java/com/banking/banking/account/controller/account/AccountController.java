package com.banking.banking.account.controller.account;

import com.banking.banking.account.dto.account.CreateAccountDTO;
import com.banking.banking.account.dto.account.AccountResponseDTO;
import com.banking.banking.account.entity.account.AccountStatus;
import com.banking.banking.account.service.account.ChangeAccountStatusService;
import com.banking.banking.account.service.account.CreateAccountService;
import com.banking.banking.account.service.account.GetAccountService;
import com.banking.banking.account.service.account.GetBalanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final CreateAccountService createAccountService;
    private final GetAccountService getAccountService;
    private final ChangeAccountStatusService changeAccountStatusService;
    private final GetBalanceService getBalanceService;

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponseDTO create(@RequestHeader("Idempotency-Key") UUID idempotencyKey,
                                    @Valid @RequestBody CreateAccountDTO request) {
        return createAccountService.execute(idempotencyKey, request);
    }

    @GetMapping
    public PagedModel<AccountResponseDTO> getAllCustomer(
            @RequestParam UUID customerId,
            @PageableDefault(size = 10, sort = "openedAt") Pageable pageable) {
        return new PagedModel<>(getAccountService.execute(customerId, pageable));
    }

    @PatchMapping("/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeStatus(@RequestParam UUID accountId, @RequestParam AccountStatus status) {
        changeAccountStatusService.execute(accountId, status);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(@RequestParam UUID accountId) {
        changeAccountStatusService.execute(accountId, AccountStatus.CLOSED);
    }

    @GetMapping("balance")
    public BigDecimal getBalance(@RequestParam UUID accountId) {
        return getBalanceService.execute(accountId);
    }
}
