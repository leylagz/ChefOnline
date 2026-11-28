package com.chefonline.dto.wallet;

import com.chefonline.enums.WalletTransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record WalletTransactionResponse(

        Long id,

        WalletTransactionType type,

        BigDecimal amount,

        Long referenceId,

        Instant createdAt

) {
}
