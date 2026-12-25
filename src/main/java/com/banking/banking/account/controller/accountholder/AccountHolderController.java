package com.banking.banking.account.controller.accountholder;

import com.banking.banking.account.dto.accountholder.AccountHolderResponseDTO;
import com.banking.banking.account.service.accountholder.AddJointService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/account-holder")
@RequiredArgsConstructor
public class AccountHolderController {

    private final AddJointService addJointService;

    @PostMapping("/add-joint")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountHolderResponseDTO addJoint(@RequestParam UUID accountId, @RequestParam UUID customerId) {
        return addJointService.execute(accountId, customerId);
    }
}
