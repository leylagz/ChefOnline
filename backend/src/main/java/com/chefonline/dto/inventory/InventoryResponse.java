package com.chefonline.dto.inventory;

import com.chefonline.enums.Unit;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record InventoryResponse(
        Long id,
        String name,
        BigDecimal quantity,
        Unit unit,
        LocalDate expirationDate,
        boolean expired,
        Instant createdAt
) {
}
