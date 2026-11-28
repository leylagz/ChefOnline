package com.chefonline.dto.verification;

import com.chefonline.enums.CookingStatus;

import java.time.Instant;

public record VerificationResponse(

        Long verificationId,

        Long sessionId,

        boolean aiMatches,

        String aiReason,

        CookingStatus status,

        Instant createdAt

) {
}
