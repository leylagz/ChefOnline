package com.chefonline.dto.cooking;

import com.chefonline.enums.CookingStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record CookingResponse(

        Long sessionId,

        Long recipeId,

        String recipeTitle,

        CookingStatus status,

        BigDecimal rewardUsd,

        Instant startedAt

) {
}
