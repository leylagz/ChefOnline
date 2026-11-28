package com.chefonline.dto.verification;

import com.chefonline.enums.CookingStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record AdminVerificationResponse(

        Long verificationId,

        Long sessionId,

        String userEmail,

        String recipeTitle,

        boolean aiMatches,

        String aiReason,

        CookingStatus status,

        BigDecimal rewardUsd,

        String reviewedBy,

        Instant reviewedAt,

        String reviewReason

) {
}
