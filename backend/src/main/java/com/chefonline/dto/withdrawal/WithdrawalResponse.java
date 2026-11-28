package com.chefonline.dto.withdrawal;

import com.chefonline.enums.WithdrawalStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WithdrawalResponse(

        Long id,

        String userEmail,

        BigDecimal amount,

        UUID requestKey,

        String cardHolder,

        String cardAccount,

        WithdrawalStatus status,

        String paymentMethod,

        String reviewedBy,

        String reviewReason,

        Instant reviewedAt,

        Instant createdAt

) {
}