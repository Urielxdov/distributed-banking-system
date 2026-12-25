package com.banking.banking.account.dto.accountholder;

import com.banking.banking.account.entity.accountholder.HolderType;

import java.time.LocalDateTime;
import java.util.UUID;

public record AccountHolderResponseDTO(
        UUID accountHoldersId,
        UUID accountId,
        UUID customerId,
        HolderType holderType,
        LocalDateTime joinedAt
) {
}
