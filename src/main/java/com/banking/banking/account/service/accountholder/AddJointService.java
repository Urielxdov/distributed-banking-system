package com.banking.banking.account.service.accountholder;

import com.banking.banking.account.dto.accountholder.AccountHolderResponseDTO;
import com.banking.banking.account.entity.accountholder.HolderType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddJointService {
    private final CreateAccountHoldersService createAccountHoldersService;

    @Transactional
    public AccountHolderResponseDTO execute(UUID accountId, UUID customerId) {
        return createAccountHoldersService.execute(accountId, customerId, HolderType.JOINT);
    }
}
