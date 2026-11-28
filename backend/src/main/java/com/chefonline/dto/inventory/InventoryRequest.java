package com.chefonline.dto.inventory;

import com.chefonline.enums.Unit;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class InventoryRequest {

    @NotBlank(message = "Ingredient name is required")
    @Size(max = 100)
    private String name;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    @Digits(integer = 10, fraction = 6)
    private BigDecimal quantity;

    @NotNull(message = "Unit is required")
    private Unit unit;

    @FutureOrPresent(message = "Expiration date cannot be in the past")
    private LocalDate expirationDate;
}
